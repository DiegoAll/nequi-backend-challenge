# Arquitectura y costos en AWS

Qué hace cada componente del despliegue, por qué está y cuánto cuesta. La fuente de verdad es el código en `deploy/terraform/`; el diagrama está en [Deployment_Architecture.png](assets/Deployment_Architecture.png) y las decisiones en [DECISIONS.md](DECISIONS.md) (ADR-004, ADR-007, ADR-009 y ADR-010).

## Resumen de costos

Costo estimado del entorno encendido: unos **70 USD al mes** (unos 2,3 USD al día). Los cuatro interface endpoints,
el NLB y Fargate son casi todo el costo. Con el crédito de la cuenta alcanza de sobra para la revisión del reto;
después se destruye con `terraform destroy`. Una alerta de AWS Budgets avisa al 80 % y al 100 % del presupuesto.

| Componente | Costo aproximado al mes |
|---|---|
| Interface endpoints (`ecr.api`, `ecr.dkr`, `logs`, `ssm`), en una sola AZ | ~29 USD |
| ECS Fargate (1 tarea, 0.5 vCPU, 1 GB) | ~18 USD |
| NLB interno | ~16 USD más uso |
| KMS (dos CMK: tabla y secretos) | 2 USD |
| API Gateway, DynamoDB on-demand, CloudWatch Logs, ECR y S3 | Centavos a esta escala |
| VPC, subredes, security groups, NACL, gateway endpoints, IAM y Parameter Store estándar | Gratis |

Región: `us-east-1`. Entorno: `dev`. Todo se crea y se destruye con Terraform.

## Recorrido de una petición

1. El cliente pide un token en `POST /api/v1/auth/token` y luego llama por HTTPS al **API Gateway REST** con los headers
   `x-api-key` y `Authorization: Bearer <token>`.
2. API Gateway valida la API key, aplica el usage plan (límite de peticiones), valida el body y los parámetros de
   ruta contra `docs/openapi.yaml` y reenvía la petición tal cual (integración `HTTP_PROXY`).
3. La petición entra a la VPC por el **VPC Link**, que es una conexión PrivateLink administrada por AWS.
4. El **NLB interno** recibe la conexión TCP en el puerto 8080 y la pasa a la IP de la tarea de Fargate.
5. La aplicación **Spring Boot** en **ECS Fargate** valida el token y el scope con **Spring Security**, procesa la
   petición y lee o escribe en **DynamoDB** a través del **gateway endpoint** de DynamoDB, sin salir a Internet.
6. La respuesta vuelve por el mismo camino. Los headers de seguridad los agrega la aplicación.

Por fuera del camino de la petición, al arrancar una tarea, Fargate descarga la imagen de **ECR** (con los
endpoints `ecr.api`, `ecr.dkr` y el gateway de S3), lee los secretos de **Parameter Store** (endpoint `ssm`) y envía
los logs a **CloudWatch Logs** (endpoint `logs`).

## Componentes

| Componente | Qué es | Para qué está aquí | Configuración clave | Costo aprox. | Estado |
|---|---|---|---|---|---|
| API Gateway REST | Puerta de entrada administrada | Único punto expuesto a Internet. Controla quién entra y cuánto | 9 operaciones generadas desde `openapi.yaml`; API key obligatoria; usage plan 10 rps, ráfaga 20, cuota 10.000 al mes; throttling del stage 20 rps, ráfaga 40; validación de requests; access logs sin headers ni bodies | Por millón de peticiones (despreciable en el reto) | Implementado |
| VPC Link (v1) | Conexión privada de API Gateway hacia la VPC | API Gateway vive fuera de la VPC; sin el VPC Link no puede llegar a un backend privado | Apunta al NLB interno | Sin costo propio | Implementado |
| NLB interno | Balanceador de capa 4 (TCP) sin IP pública | El VPC Link v1 de un API REST solo puede apuntar a un NLB. Además reparte tráfico y retira tareas no sanas | Listener TCP 8080; target type `ip`; health check HTTP `/actuator/health`; cross-zone | ~16 USD/mes más uso | Implementado |
| ECS Fargate | Contenedores sin administrar servidores | Corre la API | 1 tarea, 0.5 vCPU, 1 GB; sin IP pública; Docker Hardened Image con usuario 65532; Spring Security valida JWT y scopes; filesystem raíz de solo lectura; `drop ALL`; sin ECS Exec; circuit breaker con rollback | ~18 USD/mes | Implementado |
| ECR | Registro privado de imágenes | Guarda la imagen que despliega Fargate | Tags inmutables; scan on push (basic, gratis); lifecycle de 10 imágenes; cifrado con la llave `aws/ecr` | Centavos por GB | Implementado |
| DynamoDB | Base de datos NoSQL administrada | Persistencia en la nube (requisito del reto) | Tabla única + `gsi1`; on-demand; PITR; cifrado con CMK; resource policy que niega el plano de datos fuera del VPC endpoint | Por petición (centavos) | Implementado |
| KMS CMK | Llave de cifrado propia | Cifra la tabla con una llave cuya política controlamos nosotros | Rotación anual; el rol de la tarea solo puede usarla vía DynamoDB (`kms:ViaService`) | 1 USD/mes | Implementado |
| VPC | Red privada aislada | Encierra el NLB, las tareas y los endpoints | `10.20.0.0/16`; sin Internet Gateway, sin NAT, sin IP públicas; SG por defecto vacío | Gratis | Implementado |
| Subredes LB y app | Dos capas de subredes privadas en 2 AZ | Separar el balanceador de la aplicación con reglas distintas | Cada capa tiene su NACL y su tabla de rutas | Gratis | Implementado |
| Security groups | Firewall con estado por recurso | Encadenar quién habla con quién | `nlb` solo sale a `tasks:8080`; `tasks` solo entra desde `nlb` y solo sale por 443; `endpoints` solo entra desde `tasks` | Gratis | Implementado |
| NACLs | Firewall sin estado por subred | Segunda capa de control de red | Reglas explícitas de entrada y salida por capa | Gratis | Implementado |
| Gateway endpoint S3 | Ruta privada a S3 | ECR guarda las capas de las imágenes en S3; sin esto Fargate no puede descargar la imagen | Política limitada al bucket de capas de ECR | Gratis | Implementado |
| Gateway endpoint DynamoDB | Ruta privada a DynamoDB | La aplicación habla con DynamoDB sin salir a Internet | Política limitada a la tabla y a las acciones de la tarea | Gratis | Implementado |
| Interface endpoint `ecr.api` | ENI privada hacia la API de ECR | Autenticación y metadatos de la imagen | Private DNS; SG `endpoints` | ~7 USD/mes | Implementado |
| Interface endpoint `ecr.dkr` | ENI privada hacia el registro Docker de ECR | El protocolo de registro (manifiestos) para el `pull` | Private DNS; SG `endpoints` | ~7 USD/mes | Implementado |
| Interface endpoint `logs` | ENI privada hacia CloudWatch Logs | El driver `awslogs` envía los logs del contenedor | Private DNS; SG `endpoints` | ~7 USD/mes | Implementado |
| Interface endpoint `ssm` | ENI privada hacia Parameter Store | ECS lee los secretos de la aplicación al arrancar la tarea | Private DNS; SG `endpoints` | ~7 USD/mes | Implementado |
| Parameter Store | Almacén de configuración y secretos | Llave de firma del JWT y secretos de los clientes `reader` y `admin` | Tres parámetros `SecureString`; Terraform los crea con relleno e `ignore_changes`; los valores se ponen por CLI | Gratis (estándar) | Implementado |
| KMS CMK de secretos | Llave propia para los parámetros | Cifrar los secretos con una llave cuya política controlamos | Rotación anual; el rol de ejecución solo descifra vía SSM (`kms:ViaService`) | 1 USD/mes | Implementado |
| CloudWatch Logs | Almacén de logs | Logs de la app, access logs del API y VPC Flow Logs | Retención 14 días | Por GB ingerido (bajo) | Implementado |
| VPC Flow Logs | Registro de conexiones de red | Auditoría y diagnóstico de tráfico aceptado y rechazado | Tráfico `ALL` a CloudWatch | Por GB ingerido (bajo) | Implementado |
| IAM | Identidades y permisos | Roles separados con mínimo privilegio | Rol de ejecución (pull de ECR, logs y lectura de los tres parámetros); rol de tarea (6 acciones de DynamoDB sobre la tabla y su índice) | Gratis | Implementado |
| S3 tfstate + Budgets | Estado remoto de Terraform y alerta de costos | Estado versionado y cifrado; aviso al 80 % y 100 % del presupuesto | Bucket con versioning, SSE, bloqueo de acceso público y deny sin TLS | Centavos | Implementado (bootstrap) |
| Rol OIDC de GitHub | Identidad federada para el pipeline | Que GitHub Actions publique en ECR y despliegue sin llaves estáticas | Solo para tags `v*` y el environment `dev`; push a ECR, nueva revisión y actualización del servicio | Gratis | Implementado |
| AWS WAF | Firewall de aplicación | Reglas administradas (OWASP, IPs maliciosas) y rate limit por IP | Asociado al stage del API | ~5 USD/mes + 1 USD por regla + uso | Opcional, no se implementa |
| CloudTrail | Auditoría de llamadas a la API de AWS | Saber quién cambió qué en la cuenta | Un trail de eventos de administración | Almacenamiento en S3 | Recomendado |

## Endpoints de VPC: gateway frente a interface

Las tareas no tienen ruta a Internet, así que cada servicio de AWS que necesitan se alcanza con un endpoint.

| | Gateway endpoint | Interface endpoint |
|---|---|---|
| Servicios | Solo S3 y DynamoDB | Casi todos (ECR, CloudWatch Logs, SSM, KMS, etc.) |
| Cómo funciona | Agrega una ruta (prefix list) en la tabla de rutas de la subred | Crea una ENI con IP privada en la subred y un DNS privado |
| Tecnología | Enrutamiento de la VPC | AWS PrivateLink |
| Security group | No aplica (se controla con la política del endpoint y con el SG de la tarea) | Sí, aquí el SG `endpoints` |
| Costo | Gratis | Por hora y por AZ, más uso por GB |

En `dev` los interface endpoints se crean en una sola AZ (`single_az_interface_endpoints = true`) para reducir el
costo a la mitad. En producción irían en todas las AZ.

## Por qué API Gateway REST y no HTTP API

| Capacidad | REST API | HTTP API |
|---|---|---|
| API keys y usage plans (límite por cliente) | Sí | No |
| Validación de requests contra el contrato | Sí | No |
| Integración con AWS WAF | Sí | No |
| Resource policy (restringir por IP de origen) | Sí | No |
| Autorizador JWT nativo | No (Lambda o Cognito) | Sí |
| Precio por millón de peticiones | Mayor | Menor |
| Llegar a un backend privado | VPC Link v1 a NLB, o v2 a ALB/NLB | VPC Link v2 a ALB, NLB o Cloud Map |

La autenticación la resuelve la aplicación con Spring Security (ADR-009), así que el autorizador JWT nativo de HTTP
API no es decisivo. Lo que sí pesa son la API key, el límite por cliente, la validación de entrada en el perímetro y
la opción de WAF, que solo existen en REST.

### Las dos referencias

- `api_gateway.tf` (REST, "SummerS3"): integración directa con un servicio de AWS (tipo `AWS`, `PUT` a S3), con
  autorizador de Cognito User Pools, CORS armado a mano con métodos `OPTIONS` de tipo `MOCK`, tipos binarios para
  imágenes y deployment más stage declarados por separado.
- `api_gateway_http.tf` (HTTP API, "lambda_backend"): integración `AWS_PROXY` con Lambda (payload 2.0),
  autorizador JWT de Cognito, CORS integrado, rutas escritas como `"METODO /ruta"` y stage con `auto_deploy`.

En este proyecto la integración es de un tercer tipo: `HTTP_PROXY` con `connectionType = VPC_LINK` hacia el NLB.
Las rutas no se declaran una por una en Terraform: el módulo `api-gateway` lee `docs/openapi.yaml`, le agrega a cada
operación la extensión `x-amazon-apigateway-integration` y lo importa como `body` del API. Así el contrato es la
única fuente de las rutas.

## Mejoras identificadas

1. **Proveedor de identidad externo** con llaves asimétricas (JWKS) para separar el emisor de tokens de la API
   (ADR-009). La API solo cambia la configuración del `JwtDecoder`.
2. **VPC Link v2 con ALB interno.** AWS ya permite que un API REST llegue a un ALB sin NLB, y considera el VPC Link
   v1 como legado. El costo es similar y se gana enrutamiento por ruta; el TLS hacia el ALB sigue necesitando un
   certificado en su listener. Queda como evolución.
3. **WAF** como opción de arquitectura: reglas administradas y rate limit por IP. No se implementa en el reto.
4. **CloudTrail** y **alarmas** básicas (errores 5XX del API, tareas no sanas en el NLB).
5. **TLS entre el VPC Link y el NLB.** Hoy ese tramo va en HTTP dentro de PrivateLink.
