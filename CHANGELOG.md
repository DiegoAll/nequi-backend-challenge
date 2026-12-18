# Changelog

Todos los cambios relevantes del proyecto se registran en este archivo.

El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el proyecto usa
[Versionado Semántico](https://semver.org/lang/es/).

## [1.0.0] - 2026-12-18

Primera versión completa del reto: API desplegada en AWS con autenticación y documentación.

### Added
- Estructura del proyecto con el plugin de Clean Architecture de Bancolombia (5.5.1), imperativo, Java 21 y
  Gradle wrapper, con ArchUnit, JaCoCo y PIT.
- Franquicias: crear y renombrar (`POST /api/v1/franchises`, `PATCH /api/v1/franchises/{franchiseId}`).
- Sucursales: crear y renombrar, con la existencia de la franquicia garantizada por una transacción.
- Productos: crear, renombrar y eliminar.
- Stock: modificar el stock de un producto; nunca queda negativo.
- Producto con más stock por sucursal de una franquicia (`GET /api/v1/franchises/{franchiseId}/top-stock-products`).
- Persistencia en DynamoDB con tabla única y el índice disperso `gsi1`.
- Contrato OpenAPI en `docs/openapi.yaml`, importado por el API Gateway.
- Autenticación y autorización con Spring Security: JWT HS256 emitido por `POST /api/v1/auth/token` (client
  credentials), scopes por operación, denegación por defecto y respuestas 401 y 403 en RFC 9457.
- Entorno local con Docker Compose (API y DynamoDB Local) con las mismas restricciones que en ECS.
- Infraestructura en Terraform: estado remoto y módulos `network`, `dynamodb`, `ecr`, `nlb`, `ecs`, `api-gateway`,
  `github-oidc` y `app-secrets`.
- Secretos de la autenticación en Parameter Store (SecureString con CMK propia) y endpoint de VPC `ssm`.
- Pipeline DevSecOps en GitHub Actions: pruebas, CodeQL, gitleaks, Checkov, hadolint, SBOM con Syft, Grype,
  DAST con ZAP autenticado; en los tags, push a ECR, firma con cosign, verificación y despliegue en ECS por OIDC.
- Colección de Postman con pruebas automáticas de los endpoints y de los controles de seguridad.
- Documentación: README, decisiones de arquitectura, diseño, seguridad (OWASP API Top 10), arquitectura y costos,
  y diagramas de software, despliegue y pipeline.

### Changed
- Imagen de runtime: Docker Hardened Image (`dhi.io/eclipse-temurin:21-debian13`) fijada por digest, con el
  usuario sin privilegios 65532.
- Región de despliegue: `us-east-1`.

### Fixed
- Paquete incorrecto (`co.com.bancolombia.api`) en el `TestConfig` que genera el plugin 5.5.1.
- `/tmp` con dueño 65532 para que Tomcat arranque en Fargate con el sistema de archivos de solo lectura.
- `terraform validate` del pipeline con `sh` como entrypoint de la imagen de Terraform.

### Security
- Red privada sin Internet Gateway ni NAT, grupos de seguridad encadenados, NACL y VPC Flow Logs.
- DynamoDB cifrada con KMS y accesible solo desde el endpoint de la VPC.
- Headers de seguridad en las respuestas de la aplicación y del API Gateway.
- Ningún secreto en el repositorio ni en el estado de Terraform.
- Analítica anónima del plugin de Bancolombia desactivada y `backend.hcl` fuera del control de versiones.
