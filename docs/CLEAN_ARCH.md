.# Clean Architecture en este proyecto, explicada desde Go

## La idea en una frase

El negocio (franquicias, sucursales, productos y sus reglas) no sabe que existen HTTP, Spring ni
DynamoDB. Todo lo técnico se conecta al negocio desde afuera y se puede cambiar sin tocarlo.

## Equivalencias con una API en Go por capas

| En Go (controller, service, repository) | En este proyecto | Módulo |
|---|---|---|
| `cmd/api/controllers` (handlers) y el router | Controller REST, el *entry point* | `infrastructure/entry-points/api-rest` |
| Structs con tags `json` del request y response | DTO (`NameRequest`, `FranchiseResponse`) | `api-rest`, paquete `dto` |
| `services` (interfaz y `Default*`) | Caso de uso (`FranchiseUseCase`) | `domain/usecase` |
| `models` | Modelo de dominio (`Franchise`) | `domain/model` |
| `internal/repository` (la interfaz) | Puerto o *gateway* (`FranchiseRepository`) | `domain/model`, paquete `gateways` |
| `database/postgresql` (la implementación) | Adaptador de salida, el *driven adapter* (`FranchiseDynamoAdapter`) | `infrastructure/driven-adapters/dynamo-db` |
| `main.go` que conecta las piezas | `MainApplication` y las clases `@Configuration` | `applications/app-service` |
| Middleware | Filtros (`SecurityHeadersFilter`) y `ApiExceptionHandler` | `api-rest` |

La diferencia con el esquema en capas no está en los nombres sino en **quién define la interfaz del
repositorio**. Aquí la define el dominio, y la base de datos se adapta a ella.

## Puertos y adaptadores

**Mnemotecnia: el dominio pone el enchufe y la infraestructura trae la clavija.**

- **Puerto:** una interfaz que el dominio declara para pedir algo al mundo exterior ("necesito
  guardar y buscar franquicias"). Se llama puerto porque es un punto de conexión con forma fija,
  como un puerto USB: el dominio define la forma y no le importa qué se conecte.
- **Adaptador:** la pieza que encaja en ese puerto y habla con una tecnología concreta. Si mañana la
  tabla pasa a PostgreSQL, se escribe otro adaptador para el mismo puerto y el dominio no cambia.

En Go esto ya se conoce con otro nombre: el proverbio dice que la interfaz la define quien la
consume, no quien la implementa. `FranchiseRepository` vive junto al caso de uso que la consume, no
junto a DynamoDB. Eso es exactamente un puerto.

Hay dos tipos de adaptador:

| Tipo | Quién llama a quién | Ejemplo |
|---|---|---|
| De entrada (*entry point*, *driving*) | El adaptador llama al caso de uso | `FranchiseController` recibe HTTP e invoca `FranchiseUseCase` |
| De salida (*driven adapter*) | El caso de uso llama al adaptador a través del puerto | `FranchiseUseCase` llama a `FranchiseRepository`, que implementa `FranchiseDynamoAdapter` |

## La regla de dependencias

Las dependencias apuntan siempre hacia el centro. El módulo `model` no depende de nadie; `usecase`
depende solo de `model`; la infraestructura depende del dominio y nunca al revés. El plugin lo
verifica en cada build con la tarea `validateStructure` y con las reglas de ArchUnit de
`ArchitectureTest` (por ejemplo, ninguna clase del dominio puede llamarse `*Dynamo*` ni `*Dto`).

## Qué es un DTO

DTO significa *Data Transfer Object*: un objeto cuyo único trabajo es transportar datos a través de
un borde. En este proyecto hay tres representaciones de una franquicia y cada una vive en su capa:

| Forma | Clase | Para qué existe |
|---|---|---|
| DTO | `NameRequest`, `FranchiseResponse` | Forma del JSON del contrato (`openapi.yaml`). Valida el formato de entrada |
| Modelo de dominio | `Franchise` | Las reglas de negocio. Inmutable (`record`) |
| Ítem de base de datos | `TableItem` | Forma del ítem en DynamoDB (`pk`, `sk`, atributos) |

Separarlas permite cambiar el JSON sin tocar la tabla, y cambiar la tabla sin tocar el JSON. Los
mapeos se hacen en los bordes: el controller convierte DTO y modelo, y el adaptador convierte modelo
e ítem.

## Recorrido de una petición: crear una franquicia

1. `POST /api/v1/franchises` llega a `FranchiseController.create`. Spring convierte el JSON en un
   `NameRequest` y `@Valid` revisa que el nombre no esté vacío ni pase de 100 caracteres.
2. El controller llama `franchiseUseCase.create(name)`.
3. El caso de uso construye `Franchise.create(name)`, que genera el UUID y vuelve a validar el nombre
   (la regla vive en el dominio; la validación del DTO es una primera barrera).
4. El caso de uso llama al puerto `franchiseRepository.create(franchise)`.
5. Spring inyectó ahí `FranchiseDynamoAdapter`, que convierte el modelo en `TableItem` y escribe en
   DynamoDB con la condición `attribute_not_exists(pk)`.
6. El controller convierte el resultado en `FranchiseResponse` y responde `201 Created` con el header
   `Location`.
7. Si algo falla, `ApiExceptionHandler` traduce la excepción a un error RFC 9457
   (`application/problem+json`): `InvalidDataException` es 400, `ResourceNotFoundException` es 404 y
   cualquier otra es un 500 sin detalles internos.

## Inyección de dependencias: el `main.go` que hace Spring

En Go se arma a mano en `main.go`: se crea la conexión, se instancia el repositorio, se le pasa al
servicio y el servicio al handler. Spring hace lo mismo de forma automática: al arrancar busca las
clases marcadas como componentes, las instancia y resuelve los parámetros de sus constructores.

- `UseCasesConfig` registra como componente toda clase de `usecase` que termine en `UseCase`.
- Cuando `FranchiseUseCase` pide un `FranchiseRepository` en su constructor, Spring busca la única
  clase que implementa ese puerto (`FranchiseDynamoAdapter`) y la entrega.
- Siempre por constructor y con campos `final`, como en Go cuando se pasa todo en `New...`. La regla
  `beansShouldOnlyHaveFinalFields` de ArchUnit lo exige.

## Anotaciones usadas

| Anotación | Dónde | Qué hace | Equivalente en Go |
|---|---|---|---|
| `@RestController` | Controller | Clase que atiende HTTP y serializa la respuesta a JSON | El struct con los handlers |
| `@RequestMapping`, `@PostMapping`, `@PatchMapping` | Controller | Ruta y método HTTP de cada handler | `r.Post("/franchises", h.Create)` en el router |
| `@PathVariable` | Controller | Lee un segmento de la URL | `chi.URLParam(r, "franchiseId")` |
| `@RequestBody` | Controller | Convierte el JSON del body en el DTO | `json.NewDecoder(r.Body).Decode(&req)` |
| `@Valid`, `@NotBlank`, `@Size` | Controller y DTO | Validación declarativa del DTO antes de entrar al handler | Validación manual o con `go-playground/validator` |
| `@RestControllerAdvice`, `@ExceptionHandler` | `ApiExceptionHandler` | Manejo centralizado de errores para todos los controllers | Middleware de errores o un helper `JSONError` |
| `@Repository` | Adaptador | Marca el adaptador como componente de persistencia | El repositorio concreto que se instancia en `main.go` |
| `@Configuration`, `@Bean` | `DynamoDBConfig` | Métodos que fabrican objetos que Spring inyecta | Funciones `New...` llamadas desde `main.go` |
| `@Profile("local")`, `@Profile("!local")` | `DynamoDBConfig` | Crea un bean u otro según el entorno | Un `if env == "local"` en la inicialización |
| `@Value("${aws.region}")` | Configuración | Inyecta una propiedad de `application.yaml` o una variable de entorno | `os.Getenv("AWS_REGION")` o tu `config` con scopes |
| `@DynamoDbBean`, `@DynamoDbPartitionKey`, `@DynamoDbSortKey`, `@DynamoDbAttribute` | `TableItem` | Mapeo de la clase a un ítem de DynamoDB | Tags `dynamodbav:"pk"` del SDK de Go |
| `@SpringBootTest`, `@MockitoBean` | Pruebas del controller | Levanta el contexto web y reemplaza el caso de uso por un mock | `httptest` con un servicio falso |

## Por qué las credenciales salen de la cadena del SDK y no de un gestor de secretos

La aplicación nunca maneja llaves de AWS. El SDK busca credenciales en un orden fijo (la *default
credentials provider chain*):

- **En ECS Fargate**, la tarea tiene un rol de IAM (`task role`). AWS entrega credenciales
  temporales, que rotan solas, por un endpoint interno del contenedor. No hay nada que guardar.
- **En local**, el `docker compose` define variables de entorno con valores ficticios, porque
  DynamoDB Local no valida credenciales.

Guardar llaves de AWS en Secrets Manager o en Parameter Store sería un paso atrás: serían llaves de
larga duración, y para leer el secreto la aplicación necesitaría permisos de AWS de todas formas.
Parameter Store sí se usará para secretos que no son de AWS, como la llave de firma de los JWT en la
rama de autenticación.

## Por qué se borraron plantillas generadas por el scaffold

`gep` y `gda` generan ejemplos para que el equipo los reemplace, no código para dejar tal cual:

- `ApiRest` era un controller de muestra (`GET /api/usecase/path`).
- `DynamoDBTemplateAdapter` y `ModelEntity` tenían marcadores como `"table_name"` y
  `Object /*domain model*/`.
- `TemplateAdapterOperations` es una base genérica que asume una tabla con solo clave de partición.
  La tabla única de este proyecto usa clave compuesta (`pk` y `sk`) y escrituras condicionales, así
  que el adaptador se escribió directamente sobre `DynamoDbEnhancedClient`.

Lo que sí se conservó del scaffold: la estructura de módulos, `DynamoDBConfig` (corregido), el filtro
de headers de seguridad, la configuración de CORS, el helper de métricas y las validaciones de
arquitectura.
