# Pizza Delight

Pizza Delight is a Spring Boot backend that exposes both REST and GraphQL APIs to manage a pizza menu.

## What This Project Does

- Manages pizzas with full CRUD operations.
- Exposes REST endpoints under `/api/pizzas`.
- Exposes GraphQL queries, mutations, and subscriptions under `/graphql`.
- Persists data with Spring Data JPA (MySQL by default).
- Streams real-time GraphQL subscription events when pizzas are created, updated, or deleted.

## Core Features

- Create, list, fetch-by-id, update, and delete pizzas.
- Validation for required and valid fields (`name`, `price`).
- Shared service layer used by both REST and GraphQL APIs.
- Central not-found handling:
    - REST returns HTTP `404`.
    - GraphQL returns error classification `NOT_FOUND`.
- Reactive pub/sub for GraphQL subscriptions via Reactor `Sinks.Many`.

## Tech Stack

- Java 25
- Spring Boot 4
- Spring Web MVC
- Spring for GraphQL + WebSocket
- Spring Data JPA + Hibernate
- MySQL (runtime), H2 (tests)
- Maven

## High-Level Architecture

```mermaid
flowchart LR
    Client[Client Apps\nREST / GraphQL / Subscription] --> Rest[PizzaRestController]
    Client --> Gql[PizzaGraphqlController]
    Client --> Sub[PizzaSubscriptionController]
    Rest --> Service[PizzaService]
    Gql --> Service
    Service --> Repo[PizzaRepository\nJpaRepository]
    Repo --> DB[(MySQL)]
    Service --> Pub[PizzaSubscriptionEventPublisher\nReactor Sinks]
    Pub --> Sub
    Gql -. errors .-> GqlErr[GraphqlExceptionHandler]
```

## Package Structure

```text
src/main/java/pro/elevateme/pizzadelight
|-- PizzaDelightApplication.java
|-- controller
|   |-- PizzaRestController.java
|   |-- PizzaGraphqlController.java
|   `-- PizzaSubscriptionController.java
|-- service
|   |-- PizzaService.java
|   `-- PizzaSubscriptionEventPublisher.java
|-- repository
|   `-- PizzaRepository.java
|-- model
|   `-- Pizza.java
`-- exception
    |-- PizzaNotFoundException.java
    `-- GraphqlExceptionHandler.java
```

## UML Class Diagram

```mermaid
classDiagram
    class Pizza {
        +Long id
        +String name
        +String description
        +List~String~ toppings
        +BigDecimal price
    }

    class PizzaRestController {
        +createPizza(Pizza) ResponseEntity~Pizza~
        +getAllPizzas() ResponseEntity~List~Pizza~~
        +getPizzaById(Long) ResponseEntity~Pizza~
        +updatePizza(Long, Pizza) ResponseEntity~Pizza~
        +deletePizza(Long) ResponseEntity~Void~
    }

    class PizzaGraphqlController {
        +allPizzas() List~Pizza~
        +pizzaById(Long) Pizza
        +createPizza(CreatePizzaInput) Pizza
        +updatePizza(Long, UpdatePizzaInput) Pizza
        +deletePizza(Long) boolean
    }

    class PizzaSubscriptionController {
        +pizzaCreated() Flux~Pizza~
        +pizzaUpdated() Flux~Pizza~
        +pizzaDeleted() Flux~Long~
    }

    class PizzaService {
        +createPizza(Pizza) Pizza
        +getAllPizzas() List~Pizza~
        +getPizzaById(Long) Pizza
        +updatePizza(Long, Pizza) Pizza
        +deletePizza(Long) void
    }

    class PizzaRepository {
        <<interface>>
        +save(Pizza) Pizza
        +findAll() List~Pizza~
        +findById(Long) Optional~Pizza~
        +existsById(Long) boolean
        +deleteById(Long) void
    }

    class PizzaSubscriptionEventPublisher {
        +pizzaCreatedStream() Flux~Pizza~
        +pizzaUpdatedStream() Flux~Pizza~
        +pizzaDeletedStream() Flux~Long~
        +publishPizzaCreated(Pizza) void
        +publishPizzaUpdated(Pizza) void
        +publishPizzaDeleted(Long) void
    }

    class PizzaNotFoundException
    class GraphqlExceptionHandler {
        +resolveToSingleError(Throwable, DataFetchingEnvironment) GraphQLError
    }

    PizzaRestController --> PizzaService
    PizzaGraphqlController --> PizzaService
    PizzaSubscriptionController --> PizzaSubscriptionEventPublisher
    PizzaService --> PizzaRepository
    PizzaService --> PizzaSubscriptionEventPublisher
    PizzaRepository --> Pizza
    PizzaService ..> PizzaNotFoundException
    GraphqlExceptionHandler ..> PizzaNotFoundException
```

## Data Model and Persistence

- `Pizza` is a JPA entity.
- `id` is auto-generated.
- `toppings` is mapped as an `@ElementCollection` in a separate table `pizza_toppings`.
- Validation annotations enforce:
    - `name` is not blank.
    - `price` is not null and positive.

```mermaid
erDiagram
    PIZZA {
        BIGINT id PK
        VARCHAR name
        VARCHAR description
        DECIMAL price
    }
    PIZZA_TOPPINGS {
        BIGINT pizza_id FK
        VARCHAR topping
    }
    PIZZA ||--o{ PIZZA_TOPPINGS: has
```

## REST API Overview

Base path: `/api/pizzas`

- `POST /api/pizzas` -> create pizza (`201 Created`)
- `GET /api/pizzas` -> list pizzas (`200 OK`)
- `GET /api/pizzas/{id}` -> fetch by id (`200 OK` or `404`)
- `PUT /api/pizzas/{id}` -> update by id (`200 OK` or `404`)
- `DELETE /api/pizzas/{id}` -> delete by id (`204 No Content` or `404`)

## GraphQL API Overview

Endpoint: `/graphql`  
GraphiQL: `/graphiql`

Schema supports:

- Queries: `allPizzas`, `pizzaById(id)`
- Mutations: `createPizza`, `updatePizza`, `deletePizza`
- Subscriptions: `pizzaCreated`, `pizzaUpdated`, `pizzaDeleted`

WebSocket path for subscriptions: `/graphql`

## End-to-End Request Flow (CRUD)

```mermaid
sequenceDiagram
    actor U as User/Client
    participant C as REST or GraphQL Controller
    participant S as PizzaService
    participant R as PizzaRepository
    participant DB as Database
    participant P as EventPublisher
    U ->> C: Create/Read/Update/Delete request
    C ->> S: Delegate operation
    S ->> R: Repository call
    R ->> DB: SQL via JPA/Hibernate
    DB -->> R: Persisted/Fetched data
    R -->> S: Entity/result

    alt create/update/delete
        S ->> P: publish event
    end

    S -->> C: return result
    C -->> U: HTTP/GraphQL response
```

## Subscription Event Flow

```mermaid
sequenceDiagram
    participant Mut as Mutation (REST or GraphQL)
    participant S as PizzaService
    participant Pub as PizzaSubscriptionEventPublisher
    participant Sink as Reactor Sinks.Many
    participant SubCtrl as PizzaSubscriptionController
    participant WS as GraphQL WebSocket Client
    Mut ->> S: create/update/delete pizza
    S ->> Pub: publishPizzaCreated/Updated/Deleted(...)
    Pub ->> Sink: tryEmitNext(event)
    SubCtrl ->> Pub: subscribe to Flux streams
    Sink -->> SubCtrl: event pushed
    SubCtrl -->> WS: GraphQL subscription payload
```

## Error Handling Flow

```mermaid
flowchart TD
    A[Request for pizza by id] --> B[PizzaService.getPizzaById]
    B --> C{Pizza exists?}
    C -- Yes --> D[Return pizza]
    C -- No --> E[Throw PizzaNotFoundException]
    E --> F1[REST Controller]
    E --> F2[GraphQL Controller]
    F1 --> G1[@ResponseStatus NOT_FOUND -> HTTP 404]
F2 --> G2[GraphqlExceptionHandler maps to ErrorType.NOT_FOUND]
```

## Configuration

`src/main/resources/application.properties`:

- MySQL datasource is configured through env-backed properties:
    - `DB_URL`
    - `DB_USERNAME`
    - `DB_PASSWORD`
- `spring.jpa.hibernate.ddl-auto=update`
- `spring.jpa.open-in-view=false`
- GraphiQL enabled.
- GraphQL websocket path set to `/graphql`.

## How to Run

```bash
# Windows PowerShell
$env:DB_PASSWORD="your_password"
.\mvnw.cmd spring-boot:run
```

App defaults to `http://localhost:8080`.

## How to Test

```bash
.\mvnw.cmd test
```

Tests use H2 in-memory DB (`src/test/resources/application.properties`).

## Newcomer Notes

- Both REST and GraphQL share the same `PizzaService`, so business logic is centralized.
- Real-time updates are generated at service layer after successful write operations.
- GraphQL subscriptions are transport-only; they stream from publisher sinks.
- If you extend behavior (e.g., discount rules), add it in `PizzaService` so both APIs stay consistent.

## ADR

- Architecture decision record with one-line decision+approach summaries and AI learning prompts:
    - `docs/adr/0001-api-and-event-architecture.md`
