# Comandos y procedimientos

Registro de los procedimientos ejecutados en el proyecto, en orden. Cada bloque indica la rama,
desde qué carpeta se corre y para qué sirve.

Valores fijos del proyecto:

| Dato | Valor |
|------|-------|
| Región AWS | `us-east-1` (North Virginia) |
| Perfil AWS CLI | `diegoall-poc-lab` |
| Raíz del repositorio | `/home/diegoall/Projects/nequi-backend-challenge` |

---

## 1. Rama `feature/project-scaffold`

### 1.1 Generar la estructura con el plugin de Bancolombia (ya ejecutado)

Desde `app/`:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew ca --name=FranchisesApi --package=com.diegoall.franchises --type=IMPERATIVE --java-version=21
```

### 1.2 Requisito: Java 21 en la terminal

Gradle 9.9.3 necesita una JVM 17 o superior para arrancar. Si la terminal usa otra versión
(por ejemplo Java 11 en el usuario root), el wrapper falla con
`Gradle requires JVM 17 or later to run`. Se trabaja con el usuario `diegoall`, que tiene el
JDK 21 de SDKMAN, y no como root (root deja archivos de `build/` y `.gradle/` que luego
IntelliJ no puede escribir).

```bash
exit
whoami
java -version
echo $JAVA_HOME
sdk current java
```

Si `java -version` no muestra 21:

```bash
sdk install java 21.0.5-tem
sdk default java 21.0.5-tem
```

Si ya se corrió Gradle como root dentro del proyecto, se devuelve la propiedad de los archivos:

```bash
sudo chown -R diegoall:diegoall /home/diegoall/Projects/nequi-backend-challenge
```

### 1.3 Ver las tareas que ofrece el plugin

Solo lista las tareas del grupo; no genera ni modifica archivos.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew tasks --group "Clean Architecture"
```

### 1.4 Desactivar la analítica anónima del plugin

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew analytics --enabled false
```

### 1.5 Dejar un solo Dockerfile (el endurecido) y un solo backlog

El contenido endurecido ya quedó en `app/deployment/Dockerfile`; se elimina la copia.
El backlog vigente quedó en `docs/BACKLOG.md`; se elimina el duplicado.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
rm app/deployment/Dockerfile2
rm "docs/backlog(1).md"
```

### 1.6 Comprobar que nada sensible queda versionado

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git status --ignored
git ls-files | grep -E "tfstate|tfvars$|backend.hcl$|z-notes" || echo "OK: nada sensible versionado"
```

### 1.7 Compilar y correr las pruebas

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew clean build
```

### 1.8 Generar el entry point REST (Spring MVC sobre Tomcat)

Convierte la app en un servicio web: crea el módulo `infrastructure/entry-points` con un
controller de ejemplo y agrega Spring MVC y Tomcat. Primero se revisan las opciones de la tarea.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew help --task gep
./gradlew gep --type=RESTMVC --server=TOMCAT
./gradlew clean build
```

Opciones descartadas: `--from-swagger` (genera código desde el contrato con un generador
externo, difícil de defender línea por línea), `--swagger` (Swagger UI no se expone en el
servicio; se publica estático desde `docs/openapi.yaml`) y `--authorization` (la autenticación
se decide en su propia rama).

Corrección tras el `gep`: la plantilla del plugin 5.5.1 deja en
`api-rest/src/test/.../api/TestConfig.java` el paquete `co.com.bancolombia.api` en lugar del
paquete del proyecto y la compilación de pruebas falla. Se reemplaza por
`com.diegoall.franchises.api`. En `application.yaml` el actuator expone solo `health`
(el plugin dejaba también `prometheus`).

### 1.9 Levantar la API en local y probar el health check

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew clean build
./gradlew :app-service:bootRun
```

En otra terminal:

```bash
curl -i http://localhost:8080/actuator/health
curl -i http://localhost:8080/api/usecase/path
curl -i http://localhost:8080/actuator/prometheus
```

Se espera `200` con `{"status":"UP"}`, `200` en el controller de ejemplo y `404` en
`/actuator/prometheus`.

### 1.10 Commits y cierre de la rama

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git add app/gradle.properties
git commit -m "chore: desactivar la analitica del plugin de clean architecture"
git add app/infrastructure app/applications/app-service/src/main/resources/application.yaml
git commit -m "feat: agregar entry point rest con spring mvc y actuator health"
git add app/deployment/Dockerfile
git commit -m "chore: endurecer dockerfile con build multi-stage, distroless y usuario no root"
git add .gitignore
git commit -m "chore: excluir backend.hcl del control de versiones"
git push -u origin feature/project-scaffold
git checkout main
git merge feature/project-scaffold
git push origin main
```

---

## 3. Rama `feature/ci-pipeline`

El pipeline entra antes que las features para que cada una quede escaneada desde su primer commit.
Corre en cada push a `main` y a `feature/**`; CodeQL, Checkov y Grype suben sus hallazgos como
SARIF a la pestaña Security del repositorio. Los jobs de AWS (`publish` y `deploy`) solo corren
con tags `v*.*.*`.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git checkout -b feature/ci-pipeline
mv pipeline.yml.new .github/workflows/pipeline.yml
```

Se confirma que la tarea de cobertura que llama el pipeline existe (`jacocoTestReport`; el
plugin también ofrece `jacocoMergedReport`):

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew tasks --all | grep -i jacoco
```

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git add .github/workflows/pipeline.yml
git commit -m "ci: agregar pipeline de github actions con sast, secretos, iac, sbom y dast"
git push -u origin feature/ci-pipeline
```

Corrección de hadolint (DL4006): la etapa de build del Dockerfile usa `SHELL` con `pipefail`.
Se valida en local antes del push:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
docker run --rm -i hadolint/hadolint:v2.12.0 hadolint --failure-threshold warning - < app/deployment/Dockerfile
docker build -f app/deployment/Dockerfile -t franchises-api:local app
git add app/deployment/Dockerfile
git commit -m "fix: activar pipefail en la etapa de build del dockerfile"
git push
git checkout main
git merge feature/ci-pipeline
git push origin main
```

El repositorio se hace público: en un repositorio privado la subida de SARIF a la pestaña Security
(code scanning) requiere GitHub Advanced Security.

---

## 4. Rama `feature/local-environment`

`deploy/localstack/docker-compose.yml` levanta DynamoDB Local, un contenedor de AWS CLI que crea la
tabla `franchises` (claves `pk` y `sk`, índice `gsi1`) y la API con las mismas restricciones que en
ECS (filesystem de solo lectura, `/tmp` en tmpfs, sin capabilities). `app/.dockerignore` deja fuera
del contexto de build los directorios `build/` y `.gradle/`.

`no-new-privileges` se descartó: con la imagen distroless el kernel rechaza el exec de java. Se
comprobó así:

```bash
docker run --rm --entrypoint java franchises-api:local -version
docker run --rm --cap-drop ALL --entrypoint java franchises-api:local -version
docker run --rm --security-opt no-new-privileges:true --entrypoint java franchises-api:local -version
```

Levantar, probar y apagar el entorno. Spring Boot tarda un par de segundos en abrir el puerto
después de que el contenedor arranca, por eso se espera al health:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
docker compose -f deploy/localstack/docker-compose.yml up --build -d --wait
timeout 120 bash -c 'until curl -fsS http://localhost:8080/actuator/health; do sleep 2; done'
docker compose -f deploy/localstack/docker-compose.yml logs api
docker run --rm -e AWS_ACCESS_KEY_ID=local -e AWS_SECRET_ACCESS_KEY=local -e AWS_REGION=us-east-1 --network franchises-local_default amazon/aws-cli:2.22.35 dynamodb describe-table --table-name franchises --endpoint-url http://dynamodb-local:8000 --query "Table.[TableName,GlobalSecondaryIndexes[0].IndexName]"
docker compose -f deploy/localstack/docker-compose.yml down -v
```

El job de DAST del pipeline espera el health de la misma forma antes de lanzar ZAP.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
mv pipeline.yml.new .github/workflows/pipeline.yml
git add .github/workflows/pipeline.yml
git commit -m "ci: esperar el health check de la api antes del escaneo dast"
git add deploy/localstack/docker-compose.yml app/.dockerignore
git commit -m "feat: agregar entorno local con docker compose y dynamodb local"
git push -u origin feature/local-environment
git checkout main
git merge feature/local-environment
git push origin main
```

---

## 5. Rama `feature/franchise`

### 5.1 Generar el driven adapter de DynamoDB

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git checkout -b feature/franchise
cd app
./gradlew help --task gda
./gradlew gda --type=DYNAMODB
./gradlew clean build
```

El plugin genera el módulo `infrastructure/driven-adapters/dynamo-db`, el helper
`infrastructure/helpers/metrics` (métricas del SDK de AWS hacia Micrometer) y `ObjectMapperConfig`.

Ajustes sobre lo generado:

- `DynamoDBConfig`: el cliente remoto solo existía para los perfiles `dev`, `cer` y `pdn`, y ECS
  arranca con el perfil `cloud`; ahora usa `!local`. En local tomaba credenciales del perfil
  `default` de `~/.aws`, que no existe en el contenedor; ahora ambos usan la cadena por defecto del
  SDK (variables de entorno en local, rol de la tarea en ECS).
- El adaptador genérico (`TemplateAdapterOperations`, `DynamoDBTemplateAdapter`, `ModelEntity`)
  asume una tabla con solo clave de partición. La tabla única usa `pk` y `sk` y necesita escrituras
  condicionales, así que se reemplaza por un adaptador propio sobre `DynamoDbEnhancedClient`.
- `application.yaml` lee `AWS_REGION`, `DYNAMODB_ENDPOINT`, `DYNAMODB_TABLE_NAME` y `SERVER_PORT`,
  las mismas variables que inyectan el compose y la task definition.

Se eliminan las plantillas que ya no se usan:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
rm infrastructure/driven-adapters/dynamo-db/src/main/java/com/diegoall/franchises/dynamodb/DynamoDBTemplateAdapter.java
rm infrastructure/driven-adapters/dynamo-db/src/main/java/com/diegoall/franchises/dynamodb/ModelEntity.java
rm -r infrastructure/driven-adapters/dynamo-db/src/main/java/com/diegoall/franchises/dynamodb/helper
rm -r infrastructure/driven-adapters/dynamo-db/src/test/java/com/diegoall/franchises/dynamodb/helper
rm infrastructure/entry-points/api-rest/src/main/java/com/diegoall/franchises/api/ApiRest.java
rm infrastructure/entry-points/api-rest/src/test/java/com/diegoall/franchises/api/ApiRestTest.java
```

### 5.2 Compilar, probar y verificar de punta a punta

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew clean build
cd /home/diegoall/Projects/nequi-backend-challenge
docker compose -f deploy/localstack/docker-compose.yml up --build -d --wait
timeout 120 bash -c 'until curl -fsS http://localhost:8080/actuator/health; do sleep 2; done'
curl -i -X POST http://localhost:8080/api/v1/franchises -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
```

Con el `id` que devuelve el POST:

```bash
FRANCHISE_ID=pega-aqui-el-id
curl -i -X PATCH http://localhost:8080/api/v1/franchises/$FRANCHISE_ID -H "Content-Type: application/json" -d '{"name":"Acme Tea"}'
curl -i -X PATCH http://localhost:8080/api/v1/franchises/00000000-0000-0000-0000-000000000000 -H "Content-Type: application/json" -d '{"name":"Acme Tea"}'
curl -i -X POST http://localhost:8080/api/v1/franchises -H "Content-Type: application/json" -d '{"name":""}'
docker compose -f deploy/localstack/docker-compose.yml down -v
```

Se espera `201`, `200`, `404` y `400`; los errores en `application/problem+json`.

### 5.3 Corrección del pipeline: dependencias del plugin

En GitHub Actions el build fallaba con `Could not find org.pitest:pitest-aggregator` y otras
dependencias del plugin de Bancolombia: `settings.gradle` solo declaraba el Gradle Plugin Portal, que
ya no sirve esas librerías. En local funcionaba porque estaban en la caché de `~/.gradle`. Se agrega
`mavenCentral()` en `pluginManagement`.

Para reproducir el fallo en local sin la caché:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew build --refresh-dependencies
```

### 5.4 Commits atómicos de la rama

Un commit por pieza, en un orden en el que cada commit compila:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git add app/settings.gradle
git commit -m "build: resolver dependencias del plugin de bancolombia desde maven central"
git add app/build.gradle app/applications/app-service/build.gradle app/applications/app-service/src/main/java/com/diegoall/franchises/config/ObjectMapperConfig.java app/applications/app-service/src/test/java/com/diegoall/franchises/config/ObjectMapperConfigTest.java app/infrastructure/helpers app/infrastructure/driven-adapters/dynamo-db/build.gradle
git commit -m "chore: generar modulo de dynamodb y helper de metricas con el scaffold"
git add app/infrastructure/driven-adapters/dynamo-db/src/main/java/com/diegoall/franchises/dynamodb/config app/applications/app-service/src/main/resources/application.yaml
git commit -m "feat: configurar el cliente de dynamodb por perfil con la cadena de credenciales del sdk"
git add app/infrastructure/entry-points/api-rest/src/main/java/com/diegoall/franchises/api/ApiRest.java app/infrastructure/entry-points/api-rest/src/test/java/com/diegoall/franchises/api/ApiRestTest.java app/infrastructure/entry-points/api-rest/src/test/java/com/diegoall/franchises/api/TestConfig.java
git commit -m "refactor: retirar el controller de ejemplo del scaffold"
git add app/domain/model/src
git commit -m "feat: agregar modelo de franquicia con validacion de nombre e identificador"
git add app/domain/usecase/src
git commit -m "feat: agregar caso de uso para crear y renombrar franquicias"
git add app/infrastructure/driven-adapters/dynamo-db/src
git commit -m "feat: persistir franquicias en la tabla unica de dynamodb con escrituras condicionales"
git add app/infrastructure/entry-points/api-rest/src/main/java/com/diegoall/franchises/api/error
git commit -m "feat: responder errores en formato problem details (rfc 9457)"
git add app/infrastructure/entry-points/api-rest
git commit -m "feat: exponer endpoints para crear y renombrar franquicias"
git status
git log --oneline -10
git push -u origin feature/franchise
```

Cierre de la rama:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git checkout main
git merge feature/franchise
git push origin main
```

---

## 6. Rama `feature/branch`

Crear y renombrar sucursales. DynamoDB no tiene llaves foráneas, así que la creación usa
`TransactWriteItems` con dos operaciones atómicas: un `ConditionCheck` que exige que exista el ítem
de la franquicia (`FRANCHISE#id`, `META`) y un `Put` de la sucursal (`FRANCHISE#id`,
`BRANCH#branchId`) que exige que no exista. Si la franquicia no existe se cancela todo y la API
responde 404.

Las pruebas de los controllers pasan a heredar de `ControllerTestSupport`, que simula todos los casos
de uso: `TestConfig` registra todos los controllers y cada contexto necesita sus dependencias.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git checkout -b feature/branch
cd app
./gradlew clean build
cd /home/diegoall/Projects/nequi-backend-challenge
git add app/domain/model/src/main/java/com/diegoall/franchises/model/branch app/domain/model/src/test/java/com/diegoall/franchises/model/branch
git commit -m "feat: agregar modelo de sucursal asociado a su franquicia"
git add app/domain/usecase/src/main/java/com/diegoall/franchises/usecase/branch app/domain/usecase/src/test/java/com/diegoall/franchises/usecase/branch
git commit -m "feat: agregar caso de uso para crear y renombrar sucursales"
git add app/infrastructure/driven-adapters/dynamo-db
git commit -m "feat: persistir sucursales con una transaccion que exige la existencia de la franquicia"
git add app/infrastructure/entry-points/api-rest/src/test/java/com/diegoall/franchises/api/ControllerTestSupport.java app/infrastructure/entry-points/api-rest/src/test/java/com/diegoall/franchises/api/franchise
git commit -m "test: compartir el contexto web y los mocks de casos de uso entre pruebas de controllers"
git add app/infrastructure/entry-points/api-rest
git commit -m "feat: exponer endpoints para crear y renombrar sucursales"
git push -u origin feature/branch
```

Prueba de punta a punta (el `FRANCHISE_ID` sale del POST de franquicia y el `BRANCH_ID` del POST de
sucursal):

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
docker compose -f deploy/localstack/docker-compose.yml up --build -d --wait
timeout 120 bash -c 'until curl -fsS http://localhost:8080/actuator/health; do sleep 2; done'
curl -s -X POST http://localhost:8080/api/v1/franchises -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
```

Corrección de las pruebas del adaptador: un `DynamoDbTable` simulado con Mockito devuelve `null` en
su esquema y la transacción no se puede armar. Las pruebas usan un `DynamoDbEnhancedClient` real sobre
un `DynamoDbClient` simulado y verifican la petición que llegaría a DynamoDB.

### 6.1 Contrato OpenAPI para el DAST

El job de ZAP fallaba con `cp: cannot stat 'docs/openapi.yaml'`: el contrato no estaba versionado. Se
adelanta solo ese archivo, en su propia rama:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git checkout main
git checkout -b docs/api-contract
git add docs/openapi.yaml
git commit -m "docs: agregar el contrato openapi de la api de franquicias"
git push -u origin docs/api-contract
git checkout main
git merge docs/api-contract
git push origin main
```

### 6.2 Prueba de punta a punta e integración

Resultado: `201` al crear la sucursal, `404` (Franchise not found) bajo una franquicia inexistente y
`200` al renombrar.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git checkout main
git merge feature/branch
git push origin main
```

---

## 7. Rama `feature/product`

Crear, renombrar y eliminar productos. El producto vive en `FRANCHISE#franchiseId` con
`sk = PRODUCT#branchId#productId` y lleva además `gsi1pk = BRANCH#franchiseId#branchId` y
`gsi1sk = stock`, los atributos del índice `gsi1` que usa la consulta de mayor stock. La creación es
una transacción que exige que exista la sucursal; el borrado lleva `attribute_exists(pk)` para
responder 404 en lugar de 204 cuando el producto no existe.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git checkout -b feature/product
cd app
./gradlew clean build
cd /home/diegoall/Projects/nequi-backend-challenge
git add app/domain/model/src/main/java/com/diegoall/franchises/model/common/Stock.java app/domain/model/src/main/java/com/diegoall/franchises/model/product app/domain/model/src/test/java/com/diegoall/franchises/model/product
git commit -m "feat: agregar modelo de producto con regla de stock no negativo"
git add app/domain/usecase/src/main/java/com/diegoall/franchises/usecase/product app/domain/usecase/src/test/java/com/diegoall/franchises/usecase/product
git commit -m "feat: agregar caso de uso para crear, renombrar y eliminar productos"
git add app/infrastructure/driven-adapters/dynamo-db
git commit -m "feat: persistir productos con indice por sucursal para consultar stock"
git add app/infrastructure/entry-points/api-rest/src/test/java/com/diegoall/franchises/api/ControllerTestSupport.java
git commit -m "test: simular el caso de uso de productos en las pruebas de controllers"
git add app/infrastructure/entry-points/api-rest
git commit -m "feat: exponer endpoints para crear, renombrar y eliminar productos"
git push -u origin feature/product
```

Prueba de punta a punta. Los ids se capturan con `jq` y cada llamada imprime solo el código HTTP:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
docker compose -f deploy/localstack/docker-compose.yml up --build -d --wait
timeout 120 bash -c 'until curl -fsS http://localhost:8080/actuator/health; do sleep 2; done'
FRANCHISE_ID=$(curl -s -X POST http://localhost:8080/api/v1/franchises -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}' | jq -r .id)
BRANCH_ID=$(curl -s -X POST http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches -H "Content-Type: application/json" -d '{"name":"Downtown"}' | jq -r .id)
PRODUCT_ID=$(curl -s -X POST http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$BRANCH_ID/products -H "Content-Type: application/json" -d '{"name":"Espresso","stock":25}' | jq -r .id)
curl -s -o /dev/null -w "PATCH rename: %{http_code}\n" -X PATCH http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$BRANCH_ID/products/$PRODUCT_ID -H "Content-Type: application/json" -d '{"name":"Decaf"}'
curl -s -o /dev/null -w "DELETE: %{http_code}\n" -X DELETE http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$BRANCH_ID/products/$PRODUCT_ID
curl -s -o /dev/null -w "DELETE repetido: %{http_code}\n" -X DELETE http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$BRANCH_ID/products/$PRODUCT_ID
docker compose -f deploy/localstack/docker-compose.yml down -v
git checkout main
git merge feature/product
git push origin main
```

Resultado: `200`, `204`, `404`; producto en sucursal inexistente `404`; stock negativo `400`.

---

## 8. Rama `feature/product-stock`

`PATCH .../products/{productId}/stock` con `{"stock": n}`. El valor reemplaza al actual (no es un
incremento) y nunca es negativo. No cambia el adaptador: `update` reescribe el ítem completo y con él
`gsi1sk`, así que el índice del top de stock queda al día en cada cambio.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git checkout -b feature/product-stock
cd app
./gradlew clean build
cd /home/diegoall/Projects/nequi-backend-challenge
git add app/domain/usecase
git commit -m "feat: agregar caso de uso para actualizar el stock de un producto"
git add app/infrastructure/driven-adapters/dynamo-db
git commit -m "test: verificar que actualizar el stock reescribe la clave del indice gsi1"
git add app/infrastructure/entry-points/api-rest
git commit -m "feat: exponer endpoint para modificar el stock de un producto"
git push -u origin feature/product-stock
```

Prueba de punta a punta. El primer PATCH imprime el cuerpo para ver el stock nuevo; los otros dos solo el código HTTP:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
docker compose -f deploy/localstack/docker-compose.yml up --build -d --wait
timeout 120 bash -c 'until curl -fsS http://localhost:8080/actuator/health; do sleep 2; done'
FRANCHISE_ID=$(curl -s -X POST http://localhost:8080/api/v1/franchises -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}' | jq -r .id)
BRANCH_ID=$(curl -s -X POST http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches -H "Content-Type: application/json" -d '{"name":"Downtown"}' | jq -r .id)
PRODUCT_ID=$(curl -s -X POST http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$BRANCH_ID/products -H "Content-Type: application/json" -d '{"name":"Espresso","stock":25}' | jq -r .id)
curl -s -X PATCH http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$BRANCH_ID/products/$PRODUCT_ID/stock -H "Content-Type: application/json" -d '{"stock":40}' | jq
curl -s -o /dev/null -w "Stock negativo: %{http_code}\n" -X PATCH http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$BRANCH_ID/products/$PRODUCT_ID/stock -H "Content-Type: application/json" -d '{"stock":-5}'
curl -s -o /dev/null -w "Producto inexistente: %{http_code}\n" -X PATCH http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$BRANCH_ID/products/00000000-0000-0000-0000-000000000000/stock -H "Content-Type: application/json" -d '{"stock":40}'
docker compose -f deploy/localstack/docker-compose.yml down -v
git checkout main
git merge feature/product-stock
git push origin main
```

Resultado esperado: cuerpo con `"stock": 40`, luego `400` y `404`.

---

## 9. Rama `feature/top-stock-products`

`GET /api/v1/franchises/{franchiseId}/top-stock-products` devuelve el producto con más stock de cada
sucursal. Primero una query a la partición de la franquicia con `sk` que empieza por `BRANCH#` (las
sucursales); luego, por cada sucursal, una query al índice `gsi1` en orden descendente con `limit 1`.
Las sucursales sin productos no aparecen; una franquicia inexistente responde `404`.

Los cambios de esta rama se escribieron mientras `feature/product-stock` seguía abierta.
`git stash push -u -- app` aparta todo lo que cambió dentro de `app/`, incluidos los archivos nuevos
(`-u`), para cerrar `product-stock` (sección 8) con el código de esa rama solamente. Luego se crea la
rama nueva desde `main` y se recuperan los cambios con `git stash pop`:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git stash push -u -- app
git checkout main
git checkout -b feature/top-stock-products
git stash pop
cd app
./gradlew clean build
cd /home/diegoall/Projects/nequi-backend-challenge
git add app/domain/model
git commit -m "feat: agregar consultas de sucursales y producto con mas stock a los puertos"
git add app/domain/usecase
git commit -m "feat: agregar caso de uso del producto con mas stock por sucursal"
git add app/infrastructure/driven-adapters/dynamo-db
git commit -m "feat: consultar sucursales y producto con mas stock en dynamodb"
git add app/infrastructure/entry-points/api-rest
git commit -m "feat: exponer endpoint del producto con mas stock por sucursal"
git push -u origin feature/top-stock-products
```

Primer build: 3 pruebas nuevas de los adaptadores fallaron con `NullPointerException`. Las queries del
cliente enhanced pasan por `DynamoDbClient.queryPaginator`, un método `default` que Mockito también
reemplaza y por eso devolvía `null`. Se resolvió en el `setUp` de las pruebas con
`when(dynamoDbClient.queryPaginator(any(QueryRequest.class))).thenCallRealMethod()`, sin tocar el código
de producción.

Prueba de punta a punta: dos sucursales con productos y una vacía. La primera consulta debe traer
Espresso (40) en Downtown y Muffin (15) en Airport, sin la sucursal vacía. Luego se sube el stock de
Latte a 60 y la segunda consulta debe traer Latte en Downtown: eso prueba contra DynamoDB que cambiar
el stock reescribe `gsi1sk` y reordena el índice. Al final, `404` para una franquicia inexistente:

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
docker compose -f deploy/localstack/docker-compose.yml up --build -d --wait
timeout 120 bash -c 'until curl -fsS http://localhost:8080/actuator/health; do sleep 2; done'
FRANCHISE_ID=$(curl -s -X POST http://localhost:8080/api/v1/franchises -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}' | jq -r .id)
DOWNTOWN_ID=$(curl -s -X POST http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches -H "Content-Type: application/json" -d '{"name":"Downtown"}' | jq -r .id)
AIRPORT_ID=$(curl -s -X POST http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches -H "Content-Type: application/json" -d '{"name":"Airport"}' | jq -r .id)
curl -s -X POST http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches -H "Content-Type: application/json" -d '{"name":"Empty Branch"}' > /dev/null
curl -s -X POST http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$DOWNTOWN_ID/products -H "Content-Type: application/json" -d '{"name":"Espresso","stock":40}' > /dev/null
LATTE_ID=$(curl -s -X POST http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$DOWNTOWN_ID/products -H "Content-Type: application/json" -d '{"name":"Latte","stock":10}' | jq -r .id)
curl -s -X POST http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$AIRPORT_ID/products -H "Content-Type: application/json" -d '{"name":"Muffin","stock":15}' > /dev/null
curl -s http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/top-stock-products | jq
curl -s -X PATCH http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/branches/$DOWNTOWN_ID/products/$LATTE_ID/stock -H "Content-Type: application/json" -d '{"stock":60}' > /dev/null
curl -s http://localhost:8080/api/v1/franchises/$FRANCHISE_ID/top-stock-products | jq
curl -s -o /dev/null -w "Franquicia inexistente: %{http_code}\n" http://localhost:8080/api/v1/franchises/00000000-0000-0000-0000-000000000000/top-stock-products
docker compose -f deploy/localstack/docker-compose.yml down -v
git checkout main
git merge feature/top-stock-products
git push origin main
```

---

## 10. Rama `feature/hardened-image`

La imagen de runtime pasa de distroless a la Docker Hardened Image de Eclipse Temurin 21 (JRE), con el usuario
nonroot 65532, igual que Valkey en el reto de Mercado Libre. Las dos imágenes base quedan fijadas por digest.
`dhi.io` exige autenticación, en local y en el pipeline.

Digests obtenidos con:

```bash
docker login dhi.io -u diegoall1990
docker buildx imagetools inspect dhi.io/eclipse-temurin:21-debian13
docker buildx imagetools inspect eclipse-temurin:21-jdk
```

Secretos del pipeline (el token se pega en el prompt de la terminal, nunca en un archivo):

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
gh secret set DOCKERHUB_USERNAME --body diegoall1990 --repo DiegoAll/nequi-backend-challenge
gh secret set DOCKERHUB_TOKEN --repo DiegoAll/nequi-backend-challenge
gh secret list --repo DiegoAll/nequi-backend-challenge
```

Prueba local, commits e integración (el cambio de `container_user` en `modules/ecs` entra con la rama de
infraestructura, porque `deploy/terraform` todavía no está versionado):

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
mv pipeline.yml.new .github/workflows/pipeline.yml
docker compose -f deploy/localstack/docker-compose.yml down -v
docker compose -f deploy/localstack/docker-compose.yml up --build -d --wait
docker inspect --format '{{.Config.User}}' franchises-api:local
curl -s http://localhost:8080/actuator/health
curl -s -o /dev/null -w "POST franquicia: %{http_code}\n" -X POST http://localhost:8080/api/v1/franchises -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
docker compose -f deploy/localstack/docker-compose.yml down -v
git add app/deployment/Dockerfile
git commit -m "build: usar la imagen endurecida de Temurin 21 y fijar las imagenes base por digest"
git add .github/workflows/pipeline.yml
git commit -m "ci: autenticar en dhi.io antes de construir la imagen"
git push -u origin feature/hardened-image
gh run watch --repo DiegoAll/nequi-backend-challenge
git checkout main
git merge feature/hardened-image
git push origin main
```

---

## 11. Rama `feature/infra-dev`

Se versiona `deploy/terraform` (un commit por módulo) y se agregan: el rol OIDC de GitHub (módulo `github-oidc`),
`ignore_changes = [task_definition]` en el servicio ECS, las gateway responses con headers de seguridad y el ajuste
del job `deploy` para partir de la última revisión de la task definition.

### 11.1 Integrar la imagen endurecida y crear la rama

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
gh run list --repo DiegoAll/nequi-backend-challenge --limit 3
git checkout main
git merge feature/hardened-image
git push origin main
git checkout -b feature/infra-dev
```

### 11.2 Validar Terraform

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/deploy/terraform
terraform fmt -check -recursive
cd environments/dev
terraform init -backend-config=backend.hcl
terraform validate
```

### 11.3 Commits por módulo (antes, comprobar que no entra estado, tfvars ni planes)

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
git add --dry-run deploy/terraform
git add deploy/terraform/bootstrap
git commit -m "feat: agregar bootstrap del estado remoto de terraform y alerta de presupuesto"
git add deploy/terraform/modules/network
git commit -m "feat: agregar red privada sin salida a internet con endpoints de vpc"
git add deploy/terraform/modules/dynamodb
git commit -m "feat: agregar tabla dynamodb cifrada con kms y restringida al endpoint de vpc"
git add deploy/terraform/modules/ecr
git commit -m "feat: agregar repositorio ecr con tags inmutables y escaneo al publicar"
git add deploy/terraform/modules/nlb
git commit -m "feat: agregar nlb interno para el vpc link del api gateway"
git add deploy/terraform/modules/ecs
git commit -m "feat: agregar servicio ecs fargate endurecido con roles de minimo privilegio"
git add deploy/terraform/modules/api-gateway
git commit -m "feat: agregar api gateway rest generado desde el contrato openapi"
git add deploy/terraform/modules/github-oidc
git commit -m "feat: agregar rol oidc para que github actions publique y despliegue"
git add deploy/terraform/environments/dev
git commit -m "feat: componer el entorno dev con todos los modulos"
mv pipeline.yml.new .github/workflows/pipeline.yml
git add .github/workflows/pipeline.yml
git commit -m "ci: desplegar a partir de la ultima revision de la task definition"
git push -u origin feature/infra-dev
```

### 11.4 Primer despliegue

El servicio ECS arranca con la imagen `0.0.1` (`image_tag` en `terraform.tfvars`), así que primero se crea solo
el repositorio de ECR y se sube esa imagen desde la máquina local.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/deploy/terraform/environments/dev
terraform apply -target=module.ecr
cd /home/diegoall/Projects/nequi-backend-challenge
REGISTRY="$(aws sts get-caller-identity --profile diegoall-poc-lab --query Account --output text).dkr.ecr.us-east-1.amazonaws.com"
aws ecr get-login-password --region us-east-1 --profile diegoall-poc-lab | docker login --username AWS --password-stdin "$REGISTRY"
docker build -f app/deployment/Dockerfile -t "$REGISTRY/nequi-franchises-dev:0.0.1" app
docker push "$REGISTRY/nequi-franchises-dev:0.0.1"
cd deploy/terraform/environments/dev
terraform plan -out=tfplan
terraform apply tfplan
```

### 11.5 Prueba por el API Gateway

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/deploy/terraform/environments/dev
URL="$(terraform output -raw invoke_url)"
KEY="$(terraform output -raw api_key_value)"
curl -s -D - -o /dev/null -X POST "$URL/api/v1/franchises" -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
curl -s -w "\nCon API key: %{http_code}\n" -X POST "$URL/api/v1/franchises" -H "x-api-key: $KEY" -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
curl -s -o /dev/null -w "Actuator por el gateway: %{http_code}\n" -H "x-api-key: $KEY" "$URL/actuator/health"
```

Resultado esperado: `403` con los headers `strict-transport-security`, `x-content-type-options`, `x-frame-options`
y `cache-control`; `201` con la API key; `403` para `/actuator` porque esa ruta no existe en el gateway.

### 11.6 Configuración de GitHub para el pipeline

`gh` 2.4 no trae `gh variable`, así que la variable se crea con la API.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/deploy/terraform/environments/dev
gh api -X PUT repos/DiegoAll/nequi-backend-challenge/environments/dev
gh api -X POST repos/DiegoAll/nequi-backend-challenge/actions/variables -f name=AWS_ROLE_ARN -f value="$(terraform output -raw github_actions_role_arn)"
gh api repos/DiegoAll/nequi-backend-challenge/actions/variables
```

### 11.7 Corrección del primer despliegue (volumen `/tmp` en Fargate)

El primer despliegue falló con `AccessDeniedException` sobre `/tmp/tomcat.8080...`. En Fargate, el volumen
montado en `/tmp` se crea como root con permisos 0755, y la aplicación corre como el usuario 65532. Se corrigió en
el Dockerfile: `/tmp` se copia con dueño 65532 y se declara `VOLUME ["/tmp"]` después de `USER`, de modo que ECS
copia el contenido y los permisos al volumen.

Prueba local que simula Fargate (sistema de archivos de solo lectura y `/tmp` como volumen):

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
docker build -f app/deployment/Dockerfile -t nequi-franchises:fargate-test app
docker run --rm --read-only --mount type=volume,dst=/tmp nequi-franchises:fargate-test
```

Resultado esperado: `Started MainApplication`.

Publicación de la versión corregida. `REGISTRY` debe definirse en la misma terminal; si queda vacía, el push falla
con `invalid reference format` y la task definition apunta a una imagen que no existe en ECR
(`CannotPullContainer`).

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
REGISTRY="$(aws sts get-caller-identity --profile diegoall-poc-lab --query Account --output text).dkr.ecr.us-east-1.amazonaws.com"
echo "$REGISTRY"
aws ecr get-login-password --region us-east-1 --profile diegoall-poc-lab | docker login --username AWS --password-stdin "$REGISTRY"
docker build -f app/deployment/Dockerfile -t "$REGISTRY/nequi-franchises-dev:0.0.2" app
docker push "$REGISTRY/nequi-franchises-dev:0.0.2"
cd deploy/terraform/environments/dev
sed -i 's/^image_tag *=.*/image_tag = "0.0.2"/' terraform.tfvars
terraform plan -out=tfplan
terraform apply tfplan
aws ecs update-service --cluster nequi-franchises-dev --service nequi-franchises-dev --task-definition nequi-franchises-dev --force-new-deployment --region us-east-1 --profile diegoall-poc-lab --query 'service.taskDefinition' --output text
aws ecs wait services-stable --cluster nequi-franchises-dev --services nequi-franchises-dev --region us-east-1 --profile diegoall-poc-lab
aws ecs describe-services --cluster nequi-franchises-dev --services nequi-franchises-dev --region us-east-1 --profile diegoall-poc-lab --query 'services[0].deployments[*].[rolloutState,runningCount,taskDefinition]' --output text
```

El `wait` puede tardar varios minutos: incluye la descarga de la imagen, el arranque de Spring, tres health checks
del NLB cada 30 segundos y el drenaje de la tarea anterior (`deregistration_delay` de 30 segundos). Si se cancela
con `Ctrl+C`, el despliegue sigue en AWS; el `describe-services` muestra el estado.

Resultado obtenido: `COMPLETED 1 ...task-definition/nequi-franchises-dev:2`.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/deploy/terraform/environments/dev
URL="$(terraform output -raw invoke_url)"
KEY="$(terraform output -raw api_key_value)"
curl -s -w "\nCon API key: %{http_code}\n" -X POST "$URL/api/v1/franchises" -H "x-api-key: $KEY" -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
curl -s -o /dev/null -w "Sin API key: %{http_code}\n" -X POST "$URL/api/v1/franchises" -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
```

Resultado obtenido: `201` con el JSON de la franquicia creada y `403` sin API key.

## 12. Rama `feature/auth`

Autenticación y autorización con Spring Security (ADR-009) y secretos en Parameter Store (ADR-010).

### 12.1 Build, pruebas y prueba local de punta a punta

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew clean build
cd /home/diegoall/Projects/nequi-backend-challenge
docker compose -f deploy/localstack/docker-compose.yml up --build -d --wait
timeout 120 bash -c 'until curl -fsS http://localhost:8080/actuator/health > /dev/null; do sleep 2; done'
curl -s -o /dev/null -w "Sin token: %{http_code}\n" -X POST http://localhost:8080/api/v1/franchises -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
ADMIN_TOKEN="$(curl -fsS -X POST http://localhost:8080/api/v1/auth/token -H 'Content-Type: application/json' -d '{"clientId":"admin","clientSecret":"admin-local"}' | jq -r .access_token)"
READER_TOKEN="$(curl -fsS -X POST http://localhost:8080/api/v1/auth/token -H 'Content-Type: application/json' -d '{"clientId":"reader","clientSecret":"reader-local"}' | jq -r .access_token)"
echo "$ADMIN_TOKEN" | cut -d. -f2 | base64 -d 2>/dev/null; echo
curl -s -w "\nAdmin crea: %{http_code}\n" -X POST http://localhost:8080/api/v1/franchises -H "Authorization: Bearer $ADMIN_TOKEN" -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
curl -s -o /dev/null -w "Reader crea: %{http_code}\n" -X POST http://localhost:8080/api/v1/franchises -H "Authorization: Bearer $READER_TOKEN" -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
docker compose -f deploy/localstack/docker-compose.yml down -v
```

Resultado obtenido: `BUILD SUCCESSFUL`; `401` sin token; los claims `iss`, `sub`, `aud`, `iat`, `exp`, `jti` y `scope`
en el payload; `201` para el admin y `403` para el reader.

### 12.2 Commits de la rama

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
R=app/infrastructure/entry-points/api-rest
J=$R/src/main/java/com/diegoall/franchises/api
T=$R/src/test/java/com/diegoall/franchises/api
git add $R/build.gradle
git commit -m "build: agregar spring security con soporte de jwt"
git add $J/security/AuthProperties.java app/applications/app-service/src/main/resources/application.yaml
git commit -m "feat: agregar la configuracion de la autenticacion y los clientes"
git add $J/security/SecurityConfig.java $J/security/ProblemDetailsSecurityHandler.java
git commit -m "feat: proteger las rutas con jwt y scopes por operacion"
git add $J/security/TokenService.java $J/auth/AuthController.java $J/dto/TokenRequest.java $J/dto/TokenResponse.java $J/error/ApiExceptionHandler.java
git commit -m "feat: emitir el token de acceso con client credentials"
git add $T/ControllerTestSupport.java $T/auth/AuthControllerTest.java $T/security
git commit -m "test: cubrir la emision del token y la autorizacion por scope"
git add docs/openapi.yaml
git commit -m "docs: documentar el endpoint de token y el esquema bearer en el contrato"
git add deploy/localstack/docker-compose.yml
git commit -m "chore: agregar credenciales de desarrollo al entorno local"
git add .github/workflows/pipeline.yml
git commit -m "ci: autenticar el escaneo de zap con un token del entorno local"
git add deploy/terraform
git commit -m "feat: guardar los secretos de la autenticacion en parameter store"
git push -u origin feature/auth
git checkout main
git pull
git merge feature/auth
git push
```

Si la rama se creó como root, los commits fallan con `Permission denied` sobre `.git/logs`. Se corrige con
`chown -R diegoall:diegoall` sobre el repositorio y `git reset` antes de repetir los commits.

### 12.3 Despliegue en AWS (como root)

```bash
cd /home/diegoall/Projects/nequi-backend-challenge
REGISTRY="$(aws sts get-caller-identity --profile diegoall-poc-lab --query Account --output text).dkr.ecr.us-east-1.amazonaws.com"
aws ecr get-login-password --region us-east-1 --profile diegoall-poc-lab | docker login --username AWS --password-stdin "$REGISTRY"
docker build -f app/deployment/Dockerfile -t "$REGISTRY/nequi-franchises-dev:0.1.0" app
docker push "$REGISTRY/nequi-franchises-dev:0.1.0"
cd deploy/terraform/environments/dev
sed -i 's/^image_tag *=.*/image_tag = "0.1.0"/' terraform.tfvars
terraform init -input=false
terraform plan -out=tfplan
terraform apply tfplan
```

Resultado obtenido: `Apply complete! Resources: 8 added, 3 changed, 2 destroyed.` (CMK y alias de secretos, tres
parámetros, endpoint `ssm`, política del rol de ejecución, nueva task definition y nuevo deployment del API Gateway).

### 12.4 Secretos en Parameter Store (como root)

Terraform crea los parámetros con `CHANGE_ME`; los valores reales se ponen por CLI. Los secretos de cliente se
guardan en un archivo que solo lee root y nunca se imprimen en la terminal.

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/deploy/terraform/environments/dev
export AWS_PROFILE=diegoall-poc-lab AWS_REGION=us-east-1
KEY="$(terraform output -raw secrets_kms_key_alias)"
aws ssm put-parameter --name /nequi-franchises-dev/jwt-signing-key --type SecureString --key-id "$KEY" --overwrite --value "$(openssl rand -base64 48)" --query Version --output text
ADMIN_SECRET="$(openssl rand -hex 24)"
READER_SECRET="$(openssl rand -hex 24)"
aws ssm put-parameter --name /nequi-franchises-dev/clients/admin-secret --type SecureString --key-id "$KEY" --overwrite --value "{bcrypt}$(docker run --rm httpd:2.4-alpine htpasswd -nbBC 12 '' "$ADMIN_SECRET" | tr -d ':\n')" --query Version --output text
aws ssm put-parameter --name /nequi-franchises-dev/clients/reader-secret --type SecureString --key-id "$KEY" --overwrite --value "{bcrypt}$(docker run --rm httpd:2.4-alpine htpasswd -nbBC 12 '' "$READER_SECRET" | tr -d ':\n')" --query Version --output text
printf 'admin  %s\nreader %s\n' "$ADMIN_SECRET" "$READER_SECRET" > /root/nequi-credenciales.txt
chmod 600 /root/nequi-credenciales.txt
aws ssm get-parameters --names /nequi-franchises-dev/jwt-signing-key /nequi-franchises-dev/clients/admin-secret /nequi-franchises-dev/clients/reader-secret --query 'Parameters[].[Name,Version]' --output text
aws ecs update-service --cluster nequi-franchises-dev --service nequi-franchises-dev --task-definition nequi-franchises-dev --force-new-deployment --query 'service.taskDefinition' --output text
```

ECS lee los secretos solo al arrancar la tarea: después de rotar un valor se repite el `update-service`.

### 12.5 Prueba por el API Gateway

```bash
aws ecs describe-services --cluster nequi-franchises-dev --services nequi-franchises-dev --query 'services[0].deployments[*].[rolloutState,runningCount,taskDefinition]' --output text
URL="$(terraform output -raw invoke_url)"
API_KEY="$(terraform output -raw api_key_value)"
curl -s -o /dev/null -w "Sin token: %{http_code}\n" -X POST "$URL/api/v1/franchises" -H "x-api-key: $API_KEY" -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
ADMIN_TOKEN="$(curl -s -X POST "$URL/api/v1/auth/token" -H "x-api-key: $API_KEY" -H "Content-Type: application/json" -d "{\"clientId\":\"admin\",\"clientSecret\":\"$ADMIN_SECRET\"}" | jq -r .access_token)"
READER_TOKEN="$(curl -s -X POST "$URL/api/v1/auth/token" -H "x-api-key: $API_KEY" -H "Content-Type: application/json" -d "{\"clientId\":\"reader\",\"clientSecret\":\"$READER_SECRET\"}" | jq -r .access_token)"
curl -s -w "\nAdmin crea: %{http_code}\n" -X POST "$URL/api/v1/franchises" -H "x-api-key: $API_KEY" -H "Authorization: Bearer $ADMIN_TOKEN" -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
curl -s -o /dev/null -w "Reader crea: %{http_code}\n" -X POST "$URL/api/v1/franchises" -H "x-api-key: $API_KEY" -H "Authorization: Bearer $READER_TOKEN" -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
curl -s -o /dev/null -w "Sin API key: %{http_code}\n" -X POST "$URL/api/v1/auth/token" -H "Content-Type: application/json" -d '{"clientId":"admin","clientSecret":"x"}'
```

Resultado obtenido: `COMPLETED 1 ...:3`; `401` sin token; `201` para el admin; `403` para el reader; `403` sin API
key (lo responde el API Gateway). Mientras el rollout está en `IN_PROGRESS` responde la tarea anterior, sin
autenticación.

---

## 2. Infraestructura (cuenta nueva, North Virginia)

### 2.1 Verificar la identidad del perfil

```bash
aws sts get-caller-identity --profile diegoall-poc-lab
```

### 2.2 Bootstrap del estado remoto (una sola vez por cuenta)

```bash
cd /home/diegoall/Projects/nequi-backend-challenge/deploy/terraform/bootstrap
terraform init
terraform plan -out=tfplan
terraform apply tfplan
terraform output -raw backend_config > ../environments/dev/backend.hcl
```



cd /home/diegoall/Projects/nequi-backend-challenge/app
./gradlew analytics --enabled false
./gradlew clean build