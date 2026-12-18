# Diseño por ramas

Plan de trabajo del reto. Cada rama tiene un objetivo, los archivos que toca y la versión que deja al cerrarse. 

## Reglas generales

- Una rama `feature/*` por bloque. Commits convencionales (`feat:`, `fix:`, `chore:`, `test:`,
  `refactor:`, `docs:`). Al cerrar: push de la rama, merge local en `main` y push.
- Versiones: se parte de `0.0.1`. Cada feature funcional sube el número menor (`0.1.0`, `0.2.0`...)
  y cada corrección sube el parche. La `1.0.0` se publica al final, con la documentación completa.
- La documentación (`docs/`, README) se commitea al final.

## Las tres representaciones de los datos

No se usa Hibernate ni JPA: son para bases relacionales y DynamoDB no es relacional. Los datos
viajan en tres formas distintas, cada una en su capa:

| Forma | Módulo | Tipo | Para qué |
|-------|--------|------|----------|
| DTO de petición y respuesta | `entry-points/api-rest` | `record` con anotaciones de validación | Contrato HTTP (`openapi.yaml`) |
| Modelo de dominio | `domain/model` | `record` inmutable, Java puro | Reglas de negocio |
| Entidad de DynamoDB | `driven-adapters/dynamo-db` | clase `@DynamoDbBean` | Ítems de la tabla única |

Los mapeos se hacen en los extremos: el controller convierte DTO y modelo, y el adaptador convierte
modelo y entidad. El dominio no conoce ni HTTP ni DynamoDB. Para la tabla se usa el
DynamoDB Enhanced Client del AWS SDK v2, que es lo que genera `gda --type DYNAMODB`.

---

## 0. `feature/project-scaffold` | versión: ninguna

**Objetivo:** dejar el scaffold compilando y listo para desplegar.

- Dockerfile endurecido en `app/deployment/Dockerfile`.
- `.gitignore` con `backend.hcl`.
- Región `us-east-1` en Terraform y en el pipeline.
- Analítica del plugin desactivada.
- Spring Boot Actuator en `app-service` con solo `/actuator/health` expuesto (el NLB lo usa como
  health check). Archivos: `applications/app-service/build.gradle` y `application.yaml`.

## 1. `feature/infra-dev` | versión `0.0.1`

**Objetivo:** demostrar la ruta completa (API Gateway, VPC Link, NLB, Fargate) con la imagen que
solo responde el health check.

- `modules/ecs/main.tf`: `lifecycle { ignore_changes = [task_definition] }` en el servicio.
- Build de la imagen `0.0.1`, push a ECR y `terraform apply` del entorno `dev`.
- Prueba del health a través del API Gateway. Después, `terraform destroy` hasta tener features.

## 2. `feature/local-environment` | versión: ninguna

**Objetivo:** levantar en local la API y DynamoDB Local con un solo comando.

- `deploy/localstack/docker-compose.yml` con tres servicios: `dynamodb-local`, `dynamodb-init`
  (contenedor de AWS CLI que crea la tabla y el GSI1 y termina) y `api`.
- Perfil `local` de Spring (`application-local.yaml`) con el endpoint de DynamoDB Local.
- El pipeline usa este compose para el DAST.

## 3. `feature/franchise` | versión `0.1.0`

**Objetivo:** crear y renombrar franquicias, pasando por todas las capas. Esta rama genera con el
plugin las piezas que reutilizan las siguientes.

| Capa | Archivo | Contenido |
|------|---------|-----------|
| Modelo | `model/franchise/Franchise.java` | `record` con id y nombre; valida que el nombre no esté vacío |
| Puerto | `model/franchise/gateways/FranchiseRepository.java` | `save`, `findById`, `updateName` |
| Caso de uso | `usecase/franchise/FranchiseUseCase.java` | `create` y `rename`; error de dominio si no existe |
| Adaptador | `driven-adapters/dynamo-db/...` | Implementa el puerto sobre la tabla única (PK `FRANCHISE#id`, SK `META`) |
| Entry point | `entry-points/api-rest/...` | `POST /api/v1/franchises` y `PATCH /api/v1/franchises/{id}`, DTOs y manejador de errores RFC 9457 |
| Pruebas | `src/test` de cada módulo | Caso de uso con Mockito, controller con `@WebMvcTest` |

## 4. `feature/branch` | versión `0.2.0`

Crear y renombrar sucursal. La creación usa `TransactWriteItems` con `ConditionCheck` para
garantizar que la franquicia existe.

## 5. `feature/product` | versión `0.3.0`

Crear, eliminar y renombrar producto. El producto se escribe con los atributos del GSI1 para la
consulta de mayor stock.

## 6. `feature/product-stock` | versión `0.4.0`

Modificar el stock con `ConditionExpression`: el producto debe existir y el stock no puede quedar
negativo.

## 7. `feature/top-stock-products` | versión `0.5.0`

Producto con más stock por sucursal de una franquicia: lista las sucursales y consulta el GSI1 de
cada una en orden descendente con límite 1.

## 8. `feature/hardened-image` | versión: ninguna

Imagen de runtime Docker Hardened Image (`dhi.io/eclipse-temurin:21-debian13`) fijada por digest,
usuario sin privilegios 65532 y login a `dhi.io` en el pipeline.

## 9. `feature/infra-dev` | versión: ninguna

Módulos de Terraform (`network`, `dynamodb`, `ecr`, `nlb`, `ecs`, `api-gateway`, `github-oidc`),
gateway responses con headers de seguridad, rol OIDC para el pipeline y primer despliegue en AWS.
Incluye la corrección del volumen `/tmp` de Fargate para el usuario sin privilegios.

## 10. `feature/auth` | versión: ninguna

**Objetivo:** autenticación y autorización con JWT (ADR-009) y secretos en Parameter Store (ADR-010).

- `api-rest`: Spring Security como resource server (`SecurityConfig`), emisor del token con client
  credentials (`TokenService` y `POST /api/v1/auth/token`), respuestas 401 y 403 en RFC 9457.
- Scopes por ruta: `franchises:read` en los GET, `franchises:write` al crear y renombrar,
  `inventory:admin` al modificar el stock y eliminar productos. Todo lo demás se niega.
- Clientes `reader` y `admin` con secretos en BCrypt.
- Terraform: módulo `app-secrets` (tres parámetros SecureString con CMK propia), endpoint `ssm` y
  bloque `secrets` en la task definition.
- `openapi.yaml`: ruta del token, esquema `bearerAuth` y respuestas 401.
- Docker compose con credenciales de desarrollo y ZAP autenticado con un token en el pipeline.

## Cierre | versión `1.0.0`

README, ADRs actualizados, diagramas, colección de Postman y CHANGELOG completo.
