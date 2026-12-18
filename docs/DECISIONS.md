# Registro de decisiones de arquitectura (ADR)

Decisiones técnicas del reto de franquicias de Nequi. Cada registro explica el contexto, la decisión y lo que
cuesta. Estado de todos los registros: **Aceptado** (2026-12-15), salvo que se indique otra fecha.

| # | Decisión |
|---|----------|
| 001 | Estructura del proyecto con el scaffold de Clean Architecture de Bancolombia |
| 002 | Spring MVC imperativo en lugar de WebFlux reactivo |
| 003 | Persistencia en DynamoDB con diseño de tabla única |
| 004 | Despliegue: API Gateway (REST), VPC Link, NLB interno y ECS Fargate |
| 005 | Contrato primero con OpenAPI |
| 006 | Herramientas: Java 21 y Gradle wrapper |
| 007 | Alcance de seguridad: qué se implementa y qué queda documentado |
| 008 | Flujo de trabajo con Git |
| 009 | Autenticación y autorización con Spring Security y JWT propio |
| 010 | Secretos en Parameter Store, creados por Terraform sin conocer su valor |

---

## ADR-001: Estructura del proyecto con el scaffold de Clean Architecture de Bancolombia

### Contexto

El reto es pequeño (10 endpoints con el de token), así que la estructura pesa más que la cantidad de código:
muestra cómo se organiza la solución y cómo se aíslan las reglas de negocio de los frameworks y de AWS.

El punto de partida habitual del autor (en Go) es una estructura por capas: controllers en `cmd/api/controllers`,
lógica de negocio en `services`, persistencia en `database` o `repository`, modelos compartidos en `models`, y
`internal/middleware`, `config` y `pkg` para lo transversal.

Es rápida, pero los límites son una convención. Los services suelen depender de un repositorio concreto y los
modelos los comparten todas las capas, así que nada impide que una capa importe a otra en la dirección equivocada.

### Decisión

Se usa el plugin de Gradle de código abierto
[`co.com.bancolombia.cleanArchitecture`](https://github.com/bancolombia/scaffold-clean-architecture)
(versión 5.5.1, [documentación](https://bancolombia.github.io/scaffold-clean-architecture/docs/intro/)), generando
un proyecto **imperativo** con **Java 21**.

El plugin crea un proyecto Gradle multimódulo que sigue la regla de dependencias (las dependencias apuntan hacia
adentro):

| Módulo | Capa | Contenido |
|--------|------|-----------|
| `domain/model` | Dominio | Entidades y los puertos (interfaces) que necesita el dominio |
| `domain/usecase` | Dominio | Lógica de aplicación; solo depende de `model` |
| `infrastructure/entry-points/*` | Infraestructura | Controllers REST y seguridad (adaptadores de entrada) |
| `infrastructure/driven-adapters/*` | Infraestructura | Repositorio de DynamoDB (adaptador de salida) |
| `infrastructure/helpers/*` | Infraestructura | Utilidades compartidas por los adaptadores |
| `applications/app-service` | Aplicación | `main`, configuración y registro de los casos de uso |

Equivalencia con la estructura por capas de Go:

| Estructura por capas (Go) | Módulo de Clean Architecture |
|---------------------------|------------------------------|
| controllers y rutas | `entry-points/api-rest` |
| services | `domain/usecase` |
| models | `domain/model` |
| repository y database | `driven-adapters/dynamo-db` (implementa un puerto definido en `domain/model`) |
| `main.go` y config | `applications/app-service` |
| middleware | `SecurityFilterChain` y filtros del entry point |

La diferencia clave es la dirección de la dependencia: la implementación del repositorio depende del puerto del
dominio, nunca al revés.

Tareas del plugin usadas:

- `ca`: crear la estructura del proyecto (`--type IMPERATIVE --java-version 21`).
- `gep`: generar el entry point REST (`--type RESTMVC`).
- `gda`: generar el driven adapter de DynamoDB (`--type DYNAMODB`).
- `validateStructure` y `jacocoMergedReport`: corren con el build para validar la estructura de módulos y generar
  la cobertura consolidada. El plugin también inyecta un `ArchitectureTest` (ArchUnit) en `app-service`.

### Consecuencias

- (+) Los límites entre módulos los garantiza el build, no la disciplina.
- (+) El dominio y los casos de uso se prueban sin Spring ni AWS.
- (+) Cambiar la base de datos o la capa web solo toca los adaptadores.
- (+) El proyecto generado ya trae convenciones de build, cobertura y mutation testing, así que el tiempo se
  invierte en la lógica de negocio.
- (-) Más módulos y código base de los que el problema necesita.
- (-) El plugin trae opiniones (nombres, registro de beans, Lombok) que se heredan.
- (-) El plugin recolecta analítica anónima de uso por defecto; se desactiva con
  `./gradlew analytics --enabled false`.

### Alternativas consideradas

1. **Paquetes por capa en un solo módulo** (estilo Go del autor): lo más simple, pero los límites no se validan.
2. **Proyecto hexagonal multimódulo escrito a mano**: control total, pero el tiempo se va en la plomería y no en
   el problema.
3. **Proyecto de Spring Initializr sin estructura**: el diseño dependería solo de la convención.

---

## ADR-002: Spring MVC imperativo en lugar de WebFlux reactivo

### Contexto

El reto da un punto extra por "programación funcional, reactiva", de libre escogencia. La carga es un CRUD pequeño
con poca concurrencia, el tiempo de entrega es corto y la solución debe poder defenderse línea por línea.

### Decisión

Se usa Spring MVC con el cliente síncrono de DynamoDB del AWS SDK v2, por agilidad y por el tiempo de entrega del
reto. Dentro del dominio se aplica un estilo funcional: records inmutables, streams, `Optional` y funciones puras.
El tiempo que habría exigido la programación reactiva se invierte en seguridad por diseño en cada capa del SDLC.

### Consecuencias

- (+) Código más simple, depuración estándar y pruebas con JUnit y Mockito sin `StepVerifier`.
- (+) Sin riesgo de llamadas bloqueantes dentro de un flujo reactivo.
- (-) El punto extra de programación reactiva no se cubre; la mitad funcional sí.
- Si la concurrencia se volviera un requisito real, los puertos de `domain/model` son el punto donde se
  introduciría un adaptador reactivo.

---

## ADR-003: Persistencia en DynamoDB (tabla única)

### Contexto

Los patrones de acceso son por llave y jerárquicos (franquicia, sucursal, producto), más un agregado: el producto
con más stock por sucursal de una franquicia. No hay joins ni reportes ad hoc. Un diseño en Postgres era igual de
válido, pero necesita RDS, que tiene un costo fijo, mientras que DynamoDB es serverless, a esta escala entra en la
capa gratuita y se alcanza por un gateway endpoint de VPC sin costo.

### Decisión

Una tabla con llave compuesta y un índice secundario global:

| Ítem | PK | SK | GSI1PK | GSI1SK |
|------|----|----|--------|--------|
| Franquicia | `FRANCHISE#<id>` | `META` | | |
| Sucursal | `FRANCHISE#<id>` | `BRANCH#<branchId>` | | |
| Producto | `FRANCHISE#<id>` | `PRODUCT#<branchId>#<productId>` | `BRANCH#<franchiseId>#<branchId>` | stock (número) |

- "Producto con más stock por sucursal" consulta el GSI1 disperso de cada sucursal con `ScanIndexForward=false` y
  `Limit=1`.
- La existencia del padre se garantiza con `TransactWriteItems` y `ConditionCheck`.
- La actualización del stock usa una `ConditionExpression`: el ítem debe existir y el stock nunca queda negativo.
- Tabla cifrada con una llave KMS propia y con point-in-time recovery activo.

### Consecuencias

- (+) Sin servidores que parchear ni pool de conexiones, con un costo cercano a cero.
- (-) Sin llaves foráneas: la integridad se garantiza en el código y con condiciones.
- (-) El endpoint de mayor stock hace una consulta por sucursal (aceptable a esta escala). Los reportes pesados
  favorecerían un modelo relacional.

---

## ADR-004: Despliegue en AWS

### Contexto

Objetivo: un despliegue seguro con buena relación costo beneficio, aprovisionado con Terraform. Se descartó Lambda
(arranques en frío de la JVM y poco natural para una aplicación Spring en contenedor) y EC2 (menos representativo
de un diseño moderno).

### Decisión

Recorrido de una petición:

1. El cliente llama al API Gateway REST por HTTPS.
2. El API Gateway entra a la VPC por el VPC Link.
3. El VPC Link llega a un NLB interno en subredes privadas.
4. El NLB entrega la petición a la tarea de ECS Fargate, también en subredes privadas.
5. La tarea lee y escribe en DynamoDB por un gateway endpoint de VPC.

- **API REST** (y no HTTP API) por los controles que ofrece en el perímetro: usage plans y API keys, validación de
  las peticiones contra el contrato OpenAPI, integración con WAF y resource policies.
- **VPC Link y NLB interno** (un API REST exige un NLB): el backend no tiene IP pública ni se alcanza desde
  Internet.
- **Grupos de seguridad encadenados**: el de las tareas solo acepta tráfico del NLB. Las NACL agregan una capa
  explícita sin estado.
- **Endpoints de VPC** en lugar de un NAT gateway: gateway endpoints para S3 y DynamoDB (gratis) e interface
  endpoints para ECR, CloudWatch Logs y Parameter Store (`ssm`).
- **IAM de mínimo privilegio**: el rol de la tarea solo tiene las acciones de DynamoDB que necesita sobre esta tabla
  y su índice; el rol de ejecución solo descarga la imagen, escribe logs y lee los tres parámetros de la aplicación.
- **Pipeline sin llaves**: GitHub Actions asume un rol por OIDC, limitado a los tags `v*` y al environment `dev`.
- Módulos de Terraform: `bootstrap` (estado remoto), `network`, `dynamodb`, `ecr`, `ecs`, `nlb`, `api-gateway`,
  `github-oidc` y `app-secrets`.
- AWS WAF queda **documentado, no habilitado**: aparece en la arquitectura como recomendación para producción.

### Consecuencias

- (+) Solo el API Gateway está expuesto; cada capa tiene su propio control.
- (-) Más componentes de los que necesita un CRUD pequeño; es un costo aceptado para demostrar el diseño.
- (-) El NLB y los interface endpoints cobran por hora. Mitigación: destruir el stack después de la revisión
  (`terraform destroy`) y una alerta de presupuesto.
- Existe una variante más barata (HTTP API con ALB, o tareas en subredes públicas), documentada como alternativa.

---

## ADR-005: Contrato primero con OpenAPI

### Decisión

El contrato vive en `docs/openapi.yaml` y se escribe antes que el código. Es la fuente de verdad para los
controllers, para las rutas y la validación del API Gateway (Terraform lo importa), para el DAST con ZAP y para la
colección de Postman.

El servicio desplegado **no** expone Swagger UI; el contrato se puede abrir en [Swagger Editor](https://editor.swagger.io).

### Consecuencias

- (+) El diseño de la API se revisa antes de implementarlo; un solo documento alimenta el código, el gateway y las
  pruebas.
- (-) El contrato y el código deben mantenerse alineados. Lo que no esté en el contrato no existe en el gateway, y
  ZAP prueba cada operación declarada.

---

## ADR-006: Herramientas

### Decisión

- **Java 21 (Temurin)**: LTS vigente, el mismo JDK en el IDE y en la terminal.
- **Gradle** instalado con SDKMAN (el plugin exige 9.4.1 o superior) solo para generar el **Gradle wrapper**; el
  proyecto siempre se construye con `./gradlew`.
- Terraform, Docker y AWS CLI v2 son necesarios en local; las versiones quedan fijadas en el código
  (`required_version` y versiones de los providers).

### Consecuencias

- (+) Builds reproducibles para cualquiera que clone el repositorio.
- Pendiente: fijar el checksum del wrapper (`distributionSha256Sum`) para verificar la descarga de Gradle.

---

## ADR-007: Alcance de seguridad

El reto no exige autenticación. Para no inflar el alcance y aun así mostrar diseño de seguridad, los controles se
dividen así (actualizado el 2026-12-18):

| Implementado | Solo documentado |
|--------------|------------------|
| Red privada, grupos de seguridad encadenados, NACL y endpoints de VPC | AWS WAF delante del gateway |
| API key y usage plan (límites de tráfico) en el gateway | Proveedor de identidad externo con llaves asimétricas (JWKS) |
| Validación de las peticiones contra el contrato OpenAPI | TLS entre el VPC Link y el NLB |
| Autenticación y autorización con Spring Security: JWT y scopes por operación (ADR-009) | Alarmas y tableros |
| Cifrado con KMS, IAM de mínimo privilegio y pipeline sin llaves de AWS (OIDC) | CloudTrail |
| Secretos en Parameter Store con KMS (ADR-010) | |
| Validación de entrada, errores sin detalles internos y sin datos sensibles en los logs | |
| Contenedor endurecido: build multietapa, Docker Hardened Image, usuario sin privilegios | |

Criticidad de los endpoints, que define los scopes: las consultas son de bajo riesgo, las creaciones y los cambios
de nombre de riesgo medio, y eliminar productos o cambiar el stock de riesgo alto (pérdida de datos e integridad del
inventario).

---

## ADR-008: Flujo de trabajo con Git

- `main` siempre se puede publicar. El trabajo ocurre en ramas `feature/*`, una por funcionalidad.
- Al terminar una rama: push de la rama, merge local en `main` y push, sin pull request (el reto lo desarrolla una
  sola persona). El pipeline corre en cada push, en la rama y en `main`.
- Commits atómicos con [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `test:`,
  `docs:`, `ci:`, `chore:`, `build:`).
- Versionado semántico desde `0.x`; la `1.0.0` se publica con la documentación completa. Cada tag `v*.*.*` publica,
  firma y despliega la imagen.
- Monorepo: `app/` (Spring Boot, Gradle), `deploy/terraform/` (Terraform), `deploy/localstack/` (entorno local),
  `docs/` (contrato, decisiones y diagramas) y `.github/workflows/` (CI/CD).

---

## ADR-009: Autenticación y autorización con Spring Security y JWT propio

Estado: **Aceptado** (2026-12-18).

### Contexto

Una API abierta, aunque tenga API key, no sabe quién llama ni qué puede hacer: la API key del API Gateway sirve
para limitar el tráfico, no para autenticar. Se necesitaba autenticación y autorización sin agregar costo ni un
proveedor externo, y que se pudiera probar de punta a punta en local y en el pipeline.

### Decisión

- La API actúa como **resource server** con Spring Security: valida en cada petición la firma, la expiración (con
  30 segundos de tolerancia), el issuer y la audience del JWT, y exige un scope por ruta con denegación por defecto.
- La misma API emite los tokens en `POST /api/v1/auth/token` con el flujo **client credentials**: JWT HS256 de
  15 minutos con los claims registrados del RFC 7519 (`iss`, `sub`, `aud`, `iat`, `exp`, `jti`) y `scope`.
- Dos clientes: `reader` (`franchises:read`) y `admin` (`franchises:read`, `franchises:write`, `inventory:admin`).
  Los secretos de cliente se comparan con BCrypt.
- Las respuestas 401 y 403 siguen RFC 9457 y llevan `WWW-Authenticate: Bearer` (RFC 6750).
- La API key del gateway se mantiene para los límites de tráfico: el token y la API key se complementan.

### Consecuencias

- (+) Sin costo ni servicios extra; todo vive en el repositorio y está cubierto por pruebas (401, 403 y scopes).
- (+) Migrar a un proveedor de identidad externo es un cambio de configuración: el `JwtDecoder` pasa a validar con
  JWKS (`withIssuerLocation`) y el endpoint de token se elimina. La cadena de seguridad, los scopes y las pruebas
  no cambian.
- (-) La API cumple dos roles (emisor y validador) y la llave es simétrica: si se filtra, cualquiera puede firmar
  tokens. Mitigación: la llave vive en Parameter Store cifrada con KMS y solo la lee ECS al arrancar la tarea.
- (-) No hay revocación de tokens más allá de su vida de 15 minutos.

### Alternativas consideradas

1. **Cognito o Auth0**: proveedor administrado con llaves asimétricas; descartado por costo, dependencia externa y
   preferencia del autor.
2. **Authorizer en el API Gateway** (Cognito o Lambda): rechaza el token antes de la VPC, pero agrega Cognito o una
   Lambda y deja la autorización fuera de la aplicación.
3. **IAM (SigV4)**: el más fuerte entre servicios de AWS, pero solo sirve si los consumidores están en AWS.
4. **mTLS en el API Gateway**: habitual en banca B2B; exige dominio propio, certificados y una CA.

---

## ADR-010: Secretos en Parameter Store, creados por Terraform sin conocer su valor

Estado: **Aceptado** (2026-12-18).

### Contexto

La llave de firma del JWT y los secretos de los clientes no pueden estar en el código, en el estado de Terraform ni
en la task definition. El pipeline corre gitleaks y Checkov, y un secreto versionado lo haría fallar.

### Decisión

- Terraform (módulo `app-secrets`) crea tres parámetros `SecureString` cifrados con una CMK propia, con el valor de
  relleno `CHANGE_ME` y `lifecycle { ignore_changes = [value] }`. Los valores reales se ponen una sola vez por CLI.
- ECS los inyecta como variables de entorno al arrancar la tarea (bloque `secrets` de la task definition, por ARN).
  Solo el rol de ejecución puede leerlos; la aplicación no tiene permiso sobre Parameter Store.
- Las tareas alcanzan Parameter Store por un interface endpoint `ssm`, sin salir a Internet.
- La aplicación no arranca con un valor de relleno: la llave debe tener al menos 32 bytes y cada secreto de cliente
  el prefijo de su algoritmo (`{bcrypt}`). Un paso olvidado falla cerrado.
- En local y en el DAST se usan valores de desarrollo de baja entropía, marcados con `gitleaks:allow`.

### Consecuencias

- (+) Ningún secreto vive en el repositorio ni en el estado de Terraform.
- (+) Parameter Store estándar no tiene costo; la CMK cuesta 1 USD al mes y el endpoint `ssm` unos 7 USD al mes.
- (-) Poner los valores es un paso manual documentado en `docs/COMMANDS.md`.
- Se descartó Secrets Manager (0,40 USD por secreto al mes, sin necesidad de rotación automática en el reto) y los
  argumentos write-only de Terraform (exigen Terraform 1.11 o superior y el pipeline usa 1.10).
