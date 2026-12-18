# Seguridad

Controles de seguridad del proyecto, por capa. Cada control indica dónde está implementado para que se pueda  verificar en el código. El alcance (qué se implementa y qué queda solo documentado) está decidido en `docs/DECISIONS.md`, ADR-007. La arquitectura y los costos están en [COST.md](COST.md).

## Modelo de amenazas resumido

| Activo | Amenaza | Controles principales |
|---|---|---|
| Inventario (stock de productos) | Cambios no autorizados o abuso del API | API key, usage plan, throttling |
| Disponibilidad del servicio | Ráfagas de tráfico o denegación de servicio | Throttling en el stage y por cliente, cuota mensual, circuit breaker de ECS |
| Backend y base de datos | Acceso directo desde Internet | Sin IP públicas, sin IGW ni NAT, VPC Link, security groups encadenados, resource policy de DynamoDB |
| Datos en reposo | Lectura de la tabla o de los respaldos | Cifrado con KMS CMK, permisos de KMS solo vía DynamoDB |
| Entrada del usuario | Datos malformados o maliciosos | Validación en el gateway, Bean Validation y reglas de dominio |
| Cadena de suministro | Dependencias o imagen base vulnerables, secretos en el repo | SBOM, Grype, CodeQL, gitleaks, imagen mínima, firma con Cosign |
| Cuenta de AWS | Credenciales filtradas del pipeline | OIDC sin llaves estáticas, roles de mínimo privilegio |

## OWASP API Security Top 10 (2023)

Análisis de cada riesgo contra lo que está implementado hoy. Estado: **Mitigado**, **Parcial** o **No mitigado**
(con el motivo). La edición 2023 es la vigente del proyecto OWASP API Security.

| Riesgo | Estado | Control implementado | Dónde | Brecha o siguiente paso |
|---|---|---|---|---|
| API1 Broken Object Level Authorization | No mitigado (riesgo aceptado) | Ids UUID aleatorios generados en el dominio (no enumerables) y validados como UUID | `model/common/Ids` | Sin usuarios no hay dueño de los objetos: cualquier cliente con API key accede a cualquier franquicia. Con JWT, limitar por un claim de franquicia |
| API2 Broken Authentication | Parcial | API key obligatoria para identificar al cliente; no se loguea | `docs/openapi.yaml`, `modules/api-gateway` | La API key identifica, no autentica. Autenticación de usuarios con JWT queda documentada (ADR-007) |
| API3 Broken Object Property Level Authorization | Mitigado | DTOs explícitos por operación: la entrada solo acepta `name` y `stock`; la salida solo expone campos de negocio, nunca `pk`, `sk` ni atributos del índice | `api-rest/dto`, adaptadores DynamoDB | |
| API4 Unrestricted Resource Consumption | Parcial | Throttling del stage, usage plan con cuota mensual, tamaño de nombres máximo 100, tarea con CPU y memoria fijas, alerta de presupuesto | `modules/api-gateway`, DTOs, `modules/ecs`, `bootstrap` | La consulta del top de stock hace una query por sucursal sin límite de sucursales. Agregar un tope o paginación |
| API5 Broken Function Level Authorization | No mitigado (riesgo aceptado) | Solo existen las funciones del contrato | `modules/api-gateway` | Borrar producto y cambiar stock tienen el mismo acceso que leer. Con JWT, scopes `read`, `write` y `admin` |
| API6 Unrestricted Access to Sensitive Business Flows | Parcial | Límite de peticiones por API key y por stage | `modules/api-gateway` | Sin controles anti-automatización por flujo (por ejemplo, límite específico al cambio de stock) |
| API7 Server Side Request Forgery | Mitigado | La API no recibe ni consulta URLs; la VPC no tiene salida a Internet (sin IGW ni NAT) y los endpoints solo alcanzan S3, DynamoDB, ECR y Logs con políticas restringidas | Código, `modules/network` | |
| API8 Security Misconfiguration | Mitigado | Headers de seguridad, Actuator solo `health`, errores sin detalles internos, contenedor endurecido, escaneo de IaC con Checkov, SG por defecto vacío | `SecurityHeadersFilter`, `application.yaml`, `ApiExceptionHandler`, pipeline | Headers también en las respuestas propias del API Gateway (en implementación) |
| API9 Improper Inventory Management | Mitigado | Contrato OpenAPI como única fuente de rutas; versión en la ruta (`/api/v1`); `/actuator` no se publica; un solo stage | `docs/openapi.yaml`, `modules/api-gateway` | |
| API10 Unsafe Consumption of APIs | Mitigado (no aplica) | No consume APIs de terceros; solo el SDK de AWS por TLS a través de VPC endpoints | `DynamoDBConfig`, `modules/network` | |

## Controles implementados

### Borde: API Gateway

| Control | Dónde | Qué mitiga |
|---|---|---|
| Único componente expuesto a Internet | `modules/api-gateway` | Superficie de ataque mínima |
| Solo existen las rutas del contrato; `/actuator` no se publica | `modules/api-gateway` (rutas desde `docs/openapi.yaml`) | Exposición de endpoints internos |
| API key obligatoria en todas las operaciones | `docs/openapi.yaml` (`security: api_key`) | Uso anónimo del API |
| Usage plan: 10 rps, ráfaga 20, cuota de 10.000 peticiones al mes por key | `modules/api-gateway` | Abuso por cliente |
| Throttling del stage: 20 rps, ráfaga 40 | `modules/api-gateway` | Picos que saturen el backend |
| Validación de body y parámetros contra el contrato | `x-amazon-apigateway-request-validators` | Peticiones malformadas antes de llegar a la app |
| Access logs en JSON sin headers ni bodies; `data_trace_enabled = false` | `modules/api-gateway` | Fuga de la API key o de datos en logs |
| Resource policy opcional por CIDR de origen | `allowed_source_cidrs` | Restringir el acceso a IPs conocidas |

### Red

| Control | Dónde | Qué mitiga |
|---|---|---|
| VPC sin Internet Gateway ni NAT; subredes sin IP pública | `modules/network` | Salida y entrada directa a Internet |
| Security groups encadenados por referencia: `nlb` a `tasks` por 8080, `tasks` a `endpoints` por 443 | `modules/network` | Movimiento lateral |
| Security group por defecto vaciado | `aws_default_security_group` | Recursos que queden en el SG por defecto |
| NACLs sin estado por capa (lb y app) con reglas explícitas | `modules/network` | Segunda barrera si falla un SG |
| VPC endpoints con políticas: S3 solo el bucket de capas de ECR, DynamoDB solo la tabla y las acciones de la tarea | `modules/network` | Exfiltración hacia otros buckets o tablas |
| VPC Flow Logs (`ALL`) con retención | `modules/network` | Falta de visibilidad del tráfico |
| NLB interno, sin IP pública, alcanzable solo por el VPC Link | `modules/nlb` | Exposición del backend |

### Cómputo y contenedor

| Control | Dónde | Qué mitiga |
|---|---|---|
| Build multi-stage: el JDK y Gradle no llegan a la imagen final | `app/deployment/Dockerfile` | Herramientas de más en producción |
| Imagen base distroless: sin shell ni gestor de paquetes | `app/deployment/Dockerfile` | Ejecución de comandos tras una intrusión, CVE del sistema operativo |
| Usuario no root (10001) | Dockerfile y task definition | Escalamiento de privilegios |
| Filesystem raíz de solo lectura; solo `/tmp` escribible | Task definition y compose | Persistencia de un atacante |
| `drop ALL` de capabilities (task definition y compose); `initProcessEnabled` (task definition) | `modules/ecs`, compose | Abuso de capabilities del kernel, procesos zombis |
| Sin ECS Exec (`enable_execute_command = false`) | `modules/ecs` | Shell interactiva en producción |
| Circuit breaker con rollback automático | `modules/ecs` | Despliegues rotos que dejen el servicio caído |
| Tags inmutables en ECR y scan on push | `modules/ecr` | Reemplazo silencioso de una imagen, CVE del sistema operativo |
| Puertos del entorno local publicados solo en `127.0.0.1` | `deploy/localstack/docker-compose.yml` | Exponer la API o DynamoDB Local a la red |

### Datos

| Control | Dónde | Qué mitiga |
|---|---|---|
| Cifrado de la tabla con KMS CMK y rotación anual | `modules/dynamodb` | Acceso a los datos en reposo |
| El rol de la tarea solo usa la llave a través de DynamoDB (`kms:ViaService`) | `modules/ecs` | Uso directo de la llave |
| Resource policy: deny del plano de datos fuera del VPC endpoint | `modules/dynamodb` | Acceso a la tabla con credenciales robadas desde fuera de la VPC |
| Point-in-time recovery | `modules/dynamodb` | Borrado o corrupción de datos |
| Escrituras condicionales y transacciones (`ConditionCheck`) | Adaptadores DynamoDB | Sobrescrituras accidentales e hijos sin padre |

### Identidad y permisos

| Control | Dónde | Qué mitiga |
|---|---|---|
| Rol de ejecución separado del rol de tarea | `modules/ecs` | Permisos mezclados |
| Rol de tarea con 6 acciones de DynamoDB sobre la tabla y su índice | `modules/ecs` | Exceso de privilegios |
| Rol de ejecución limitado al repositorio de ECR y al log group de la app | `modules/ecs` | Lectura de otras imágenes o logs |
| Condición `aws:SourceAccount` en las trust policies | `modules/ecs`, `modules/network` | Confused deputy |
| Credenciales de AWS por la cadena por defecto (rol de la tarea), nunca en el código | `DynamoDBConfig` | Llaves en el repositorio |

### Aplicación (secure coding)

| Control | Dónde | Qué mitiga |
|---|---|---|
| Bean Validation en los DTO (`@NotBlank`, `@Size(max=100)`, `@NotNull`, `@Min(0)`) | `api-rest/dto` | Entrada inválida |
| Reglas de dominio: nombres normalizados (máximo 100), ids UUID, stock mayor o igual a 0 | `model/common` | Entrada inválida que llegue por otra vía |
| Errores en RFC 9457 sin stack traces ni mensajes internos; 500 genérico | `ApiExceptionHandler` | Fuga de información |
| Headers de seguridad: CSP, HSTS, `X-Content-Type-Options`, `Referrer-Policy`, `Cache-Control: no-store` | `SecurityHeadersFilter` | Ataques del lado del navegador, caché de respuestas |
| Actuator solo expone `health` | `application.yaml` | Exposición de métricas, env o heap dumps |
| Reglas de arquitectura verificadas con ArchUnit | `ArchitectureTest` | Dependencias que rompan el aislamiento del dominio |

### Cadena de suministro y pipeline

| Control | Dónde | Qué mitiga |
|---|---|---|
| SAST con CodeQL | `.github/workflows/pipeline.yml` | Vulnerabilidades en el código |
| Detección de secretos con gitleaks | Pipeline | Secretos commiteados |
| Escaneo de IaC, Dockerfile y workflows con Checkov; hadolint; `terraform fmt` y `validate` | Pipeline | Malas configuraciones |
| SBOM en SPDX (Syft) y vulnerabilidades del SBOM (Grype) | Pipeline | Dependencias vulnerables |
| DAST con OWASP ZAP contra el contrato OpenAPI | Pipeline | Vulnerabilidades en ejecución |
| Hallazgos en SARIF en la pestaña Security de GitHub | Pipeline | Hallazgos que nadie ve |
| Validación del Gradle wrapper | Pipeline | Wrapper alterado |
| Firma keyless de la imagen y atestación del SBOM con Cosign | Pipeline (`publish`) | Imágenes no verificables |
| Credenciales de AWS por OIDC, sin llaves estáticas; permisos mínimos por job | Pipeline | Llaves de larga duración filtradas |
| Pruebas unitarias, cobertura (JaCoCo) y mutation testing (PIT) | Build | Regresiones |

### Escaneo de imágenes

| Capa | Qué escanea | Cuándo | Costo | Estado |
|---|---|---|---|---|
| Grype sobre el SBOM (Syft) | Paquetes del sistema operativo y dependencias de Java (jars) | En cada build del pipeline | Gratis | Implementado |
| ECR basic scanning (`scan_on_push`) | Paquetes del sistema operativo de la imagen | Al subir cada imagen a ECR | Gratis (se cobra dentro de ECR) | Implementado |
| ECR enhanced scanning (Amazon Inspector) | Sistema operativo y paquetes de lenguaje, de forma continua | Al subir y cuando salen CVE nuevos | Por imagen escaneada; 15 días de prueba en cuentas nuevas | No activado |

Se deja el escaneo básico de ECR: el escaneo de dependencias de Java ya lo cubre Grype en el pipeline, antes de que
la imagen llegue a ECR. El enhanced aporta el reescaneo continuo de imágenes ya publicadas; es la mejora natural si el
servicio sigue en producción.

### Costos y operación

| Control | Dónde | Qué mitiga |
|---|---|---|
| Alerta de presupuesto al 80 % y al 100 % | `bootstrap` | Costos inesperados |
| Estado de Terraform en S3 con versioning, cifrado, bloqueo de acceso público y deny sin TLS | `bootstrap` | Pérdida o fuga del estado |
| Retención de logs de 14 días | Módulos | Costos y datos que se acumulan sin fin |

## Recomendado o pendiente

| Control | Motivo | Costo | Estado |
|---|---|---|---|
| Rol OIDC de GitHub en Terraform | El pipeline lo usa pero no existe en el código | Gratis | En implementación |
| Headers de seguridad en las respuestas del propio API Gateway (403, 429, 400) | Hoy solo las respuestas de la app los llevan | Gratis | En implementación |
| AWS WAF con reglas administradas y rate limit por IP | Firmas de inyección, bots e IPs maliciosas antes del gateway | ~5 USD/mes + 1 USD por regla + uso | Opcional (práctica de arquitectura, no se implementa) |
| CloudTrail | Auditoría de cambios en la cuenta | Almacenamiento en S3 | Recomendado |
| Alarmas (5XX, latencia, tareas no sanas) | Detección temprana | Bajo | Recomendado |
| Imagen base con digest fijo o Docker Hardened Image | Reproducibilidad y menos CVE | Gratis | Recomendado |
| Acciones de GitHub fijadas por SHA | Ataques a la cadena de suministro de las acciones | Gratis | Recomendado |
| TLS entre el VPC Link y el backend (VPC Link v2 + ALB) | Cifrado en tránsito dentro de AWS | Similar al NLB | Documentado |
| Autenticación de usuarios (JWT propio con Spring Security) | El reto no la pide | Gratis | Documentado |

## Riesgos aceptados

- **Sin autenticación de usuarios.** El reto no la pide. La API key identifica al cliente, pero no a la persona.
  Por criticidad, el `DELETE` de producto y el cambio de stock son las operaciones de mayor riesgo.
- **Una sola tarea y endpoints en una sola AZ.** Es un entorno de evaluación; la alta disponibilidad duplica el costo.
- **Tramo VPC Link a NLB en HTTP.** Viaja dentro de PrivateLink, sin pasar por Internet.

## Reporte de vulnerabilidades

Para reportar una vulnerabilidad, usar un aviso privado en la pestaña Security del repositorio en GitHub.
