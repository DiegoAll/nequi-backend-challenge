# Backlog - Franquicias API (Nequi)

Prioridad: **P0** bloquea la entrega o el primer despliegue, **P1** necesario para el diseño acordado, **P2** mejora, **P3** opcional.
Estado: `[ ]` pendiente, `[x]` hecho.

## P0 - Antes de desplegar o entregar

- [x] Validar Terraform offline (`fmt`, `init -backend=false`, `validate`) en `bootstrap/` y `environments/dev/`.
- [ ] Aplicar el bootstrap (bucket de estado y presupuesto) con el perfil `ai-sec-lab`; generar `backend.hcl`.
- [ ] Añadir `backend.hcl` y `!backend.hcl.example` al `.gitignore`; commitear `.terraform.lock.hcl`.
- [ ] Decidir la región definitiva (los archivos dicen `us-east-1`, la consola abre en `us-east-2`) y no cambiarla después.
- [ ] Confirmar las decisiones de API que están en borrador: stock como valor absoluto >= 0, un producto por sucursal en el top de stock (empate = cualquiera), sucursales sin productos omitidas, errores RFC 9457.
- [ ] Corregir el ADR-008 (`infra/` -> `deploy/terraform/`) y decidir el idioma de `DECISIONS.md` (inglés o español).
- [ ] Revisar `gradle-wrapper.properties`: el wrapper bajó Gradle 9.9.3, no 9.4.1.
- [ ] Desactivar la analítica del plugin Bancolombia: `./gradlew analytics --enabled false`.
- [ ] Confirmar cuál es la fecha de entrega ("el próximo viernes": 18 o 25 de diciembre).

## P1 - Diseño acordado

### Aplicación (fases pendientes)
- [ ] Dominio y casos de uso con TDD (franquicia, sucursal, producto, stock, top por sucursal).
- [ ] `gep --type RESTMVC` (entry point) y `gda --type DYNAMODB` (driven adapter, tabla única + GSI1).
- [ ] Integridad con `TransactWriteItems` y condiciones de stock.
- [x] Dockerfile multi-stage (distroless, usuario 10001, FS de solo lectura) y `.dockerignore`: ver `app/deployment/Dockerfile`. Falta probar el build real.
- [ ] `deploy/localstack/docker-compose.yml` (API en :8080 + DynamoDB local); lo usa el DAST del pipeline.
- [ ] README con instrucciones de despliegue local, colección Postman, Swagger estático (GitHub Pages).

### Terraform que falta para el pipeline
- [ ] Módulo `github-oidc`: proveedor OIDC y rol con mínimo privilegio (push al repositorio ECR, `ecs:RegisterTaskDefinition`, `ecs:UpdateService`, `ecs:Describe*`, `iam:PassRole` solo a los roles de ejecución y tarea), condicionado al repositorio y a los tags `v*`.
- [ ] `lifecycle { ignore_changes = [task_definition] }` en `aws_ecs_service` (si no, `terraform apply` revierte la imagen que despliega el pipeline).
- [ ] Output del ARN del rol para guardarlo como variable `AWS_ROLE_ARN` en GitHub.
- [ ] Política de mínimo privilegio para quien ejecuta `terraform apply` (hoy se usa el usuario `terraform-ai-sec`).

### Autenticación con JWT (reemplaza la API key)
- [ ] Módulo `cognito`: user pool, resource server con scopes (`franchises/read`, `franchises/write`), app client `client_credentials`, dominio.
- [ ] `docs/openapi.yaml`: esquema de seguridad Cognito y scopes por operación.
- [ ] Módulo `api-gateway`: autorizador `COGNITO_USER_POOLS`; el usage plan queda solo para throttling.
- [ ] Actualizar README y ADR-007 (de "documentado" a "implementado").
- [ ] Verificar cómo el autorizador REST de Cognito trata el prefijo `Bearer` en el header `Authorization`.
- [ ] Opcional: Spring Security como resource server (segunda capa de validación).

### Pipeline (`.github/workflows/pipeline.yml`, ya entregado)
- [ ] Crear el environment `dev` en GitHub (con revisor requerido si se quiere aprobación).
- [ ] Guardar `AWS_ROLE_ARN` como variable del repositorio.
- [ ] Confirmar en el primer run que existen las versiones fijadas (Grype 0.84.0, ZAP 2.15.0, Syft 1.17.0, Terraform 1.10.5).
- [ ] Verificar que el scaffold trae el plugin `jacoco` (job `build-test`) y que el Dockerfile queda en `app/deployment/`.
- [ ] Quitar `--soft-fail` de Checkov cuando se revisen los hallazgos iniciales.

## P2 - Mejoras

### Pipeline
- [ ] SAST adicional: SpotBugs + find-sec-bugs (plugin en `build.gradle`).
- [ ] Formato y estilo: Spotless y Checkstyle (equivalentes a `gofmt` y `go vet`).
- [ ] SCA: Grype sobre el SBOM (ya en el pipeline) y Dependabot para dependencias y GitHub Actions. OWASP Dependency-Check descartado (NVD demasiado lento).
- [ ] SonarQube Cloud (job ya incluido, apagado): plugin `org.sonarqube`, `SONAR_TOKEN`, variable `SONAR_ENABLED=true`.
- [ ] Subir los SARIF de Grype y Checkov a la pestaña Security (el repositorio es público).
- [ ] Fijar las acciones por SHA de commit, no por tag.
- [ ] Protección de la rama `main`: PR obligatorio, checks requeridos, commits firmados.
- [ ] Alternativa de despliegue: `amazon-ecs-render-task-definition` + `amazon-ecs-deploy-task-definition` (acciones oficiales de AWS) en vez de CLI + `jq`.

### Infraestructura
- [ ] Cifrar el estado con KMS (hoy SSE-S3).
- [ ] Guardar la API key (o el client secret) en Parameter Store como `SecureString`.
- [ ] Reducir costo: un solo endpoint de interfaz o quitar `logs` si no se necesita; `desired_count = 1` en dev.
- [ ] Alta disponibilidad (documentado): `desired_count = 2`, endpoints en 2 AZ.
- [ ] WAF y TLS hasta el NLB (solo documentados en ADR-007).
- [ ] Política de recurso del API Gateway por CIDR para demos.
- [ ] Alarmas de CloudWatch (5xx, throttling, CPU/memoria de la tarea).
- [ ] Entorno `prod` reutilizando los módulos.

### Observabilidad (plus si alcanza el tiempo)
- [ ] HU-OBS-01 Métricas con Prometheus. Como operador de la API quiero consultar las métricas de la
  aplicación (latencia y tasa de errores por endpoint, uso de JVM, operaciones sobre DynamoDB) para
  detectar degradaciones antes que los usuarios.
  - El scaffold ya trae Micrometer y `micrometer-registry-prometheus`; hoy `/actuator/prometheus`
    está apagado (solo se expone `health`).
  - Criterios de aceptación: el endpoint de métricas no se publica por el API Gateway ni queda
    accesible desde internet (puerto de management separado o solo dentro de la VPC); en local,
    `docker compose` levanta Prometheus y Grafana con un tablero básico; en AWS se evalúa un
    sidecar de ADOT que envíe a Amazon Managed Service for Prometheus o a CloudWatch, con su costo
    documentado antes de activarlo.
  - Métricas propias de negocio como opcional: franquicias, sucursales y productos creados.

## P3 - Pendiente de verificar (no se pudo comprobar donde se generó)

- [ ] NLB: `enforce_security_group_inbound_rules_on_private_link_traffic = "off"` (primera sospecha si el gateway da 5xx).
- [ ] Política de recurso de DynamoDB que niega fuera del VPC endpoint.
- [ ] Permisos KMS del rol de tarea (`kms:ViaService`).
- [ ] Política del endpoint de S3 limitada al bucket de capas de ECR.
- [ ] Advertencias del import de OpenAPI (`fail_on_warnings = false`).
- [ ] `aws_api_gateway_account` es único por cuenta y región (`manage_apigw_account_cloudwatch_role = false` si ya existe).
- [ ] Primer apply en dos fases (`-target` para red, DynamoDB y ECR; luego imagen; luego el resto).
- [ ] Abrir `docs/architecture/architecture.drawio` en draw.io y confirmar que se ve bien (no se pudo renderizar).

## Documentación y flujo de trabajo

- [ ] Diagramas en `docs/architecture/` (exportar PNG del draw.io para el README).
- [ ] ADR nuevos: pipeline y despliegue por digest, JWT con Cognito, NLB y PrivateLink.
- [ ] Flujo de git evaluado: ramas `feature/*`, commits convencionales, PR por cada fase, historial limpio.
- [ ] Repositorio público: revisar que no haya secretos, cuentas ni llaves en el historial (gitleaks).
