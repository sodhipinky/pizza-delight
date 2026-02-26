# GraphQL Subscriptions Beginner Guide (Pizza Delight)

## Step-by-Step Changes Made in This Project (First)

1. Added WebSocket dependency in `pom.xml`:
    - `spring-boot-starter-websocket`
2. Enabled GraphQL WebSocket path in `application.properties`:
    - `spring.graphql.websocket.path=/graphql`
3. Extended GraphQL schema in `src/main/resources/graphql/schema.graphqls`:
    - `type Subscription`
    - `pizzaCreated: Pizza!`
    - `pizzaUpdated: Pizza!`
    - `pizzaDeleted: ID!`
4. Added `PizzaSubscriptionEventPublisher`:
    - Three Reactor sinks for create/update/delete events
    - Stream methods + publish methods
5. Added `PizzaSubscriptionController`:
    - `@SubscriptionMapping` methods:
    - `pizzaCreated()`, `pizzaUpdated()`, `pizzaDeleted()`
6. Updated `PizzaService` constructor:
    - Injected `PizzaSubscriptionEventPublisher`
7. Updated `PizzaService` write methods:
    - `createPizza` publishes created event
    - `updatePizza` publishes updated event
    - `deletePizza` publishes deleted event

## Why These Changes Were Needed

GraphQL subscriptions require:

1. A schema contract (`type Subscription`)
2. A long-lived transport (WebSocket)
3. A stream source for events (publisher + reactive sinks)
4. Resolver methods that expose streams (`@SubscriptionMapping`)
5. A place where domain events are emitted (`PizzaService`)

## What Is a GraphQL Subscription?

A GraphQL subscription keeps a connection open so the server can push updates whenever something changes.

Think of it this way:

1. Query gets data now.
2. Mutation changes data now.
3. Subscription listens for changes over time.

In this project, subscriptions stream pizza lifecycle events:

1. `pizzaCreated`
2. `pizzaUpdated`
3. `pizzaDeleted`

## What Is WebSocket and Why It Is Used Here

WebSocket is a full-duplex, long-lived connection protocol. Full-duplex means both client and server can send messages
anytime after connection is established.

Why needed:

1. Regular HTTP is request-response and short-lived.
2. Subscriptions need an always-open channel so server can send future events.
3. WebSocket is efficient for real-time push without polling.

In this project:

1. Subscriptions are served on `/graphql`
2. Configured with `spring.graphql.websocket.path=/graphql`

## End-to-End Request Flow (CRUD)

This is the regular CRUD path:

1. Client sends create/read/update/delete request.
2. Controller delegates to `PizzaService`.
3. Service calls the repository.
4. Repository talks to DB.
5. For create/update/delete, service publishes an event.
6. Controller returns normal API response.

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

This is the real-time push path:

1. Client opens GraphQL subscription over WebSocket.
2. `PizzaSubscriptionController` returns a `Flux` stream.
3. A write operation in `PizzaService` publishes event.
4. Publisher sink emits event.
5. GraphQL server pushes event payload to subscribers.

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

## WebSocket + Subscription Lifecycle (Detailed)

```mermaid
sequenceDiagram
    participant Client as GraphQL WS Client
    participant Server as Spring GraphQL Server
    participant SubCtrl as PizzaSubscriptionController
    participant Pub as PizzaSubscriptionEventPublisher
    participant Sink as Sinks.Many
    Client ->> Server: WebSocket connect (/graphql)
    Client ->> Server: connection_init
    Server -->> Client: connection_ack
    Client ->> Server: subscribe(pizzaCreated)
    Server ->> SubCtrl: invoke @SubscriptionMapping
    SubCtrl ->> Pub: pizzaCreatedStream()
    Pub -->> Server: Flux<Pizza>
    Server -->> Client: stream ready
    Note over Sink, Client: On create/update/delete, service emits event
    Sink -->> Server: event item
    Server -->> Client: next(payload)
    Client ->> Server: complete or disconnect
```

What each step means:

1. `WebSocket connect (/graphql)`
    - Client opens a long-lived socket connection to the GraphQL endpoint.
2. `connection_init`
    - Client starts GraphQL-over-WebSocket protocol for this connection.
3. `connection_ack`
    - Server accepts and confirms the connection is ready for operations.
4. `subscribe(pizzaCreated)`
    - Client sends a subscription operation and asks to listen for `pizzaCreated` events.
5. `invoke @SubscriptionMapping`
    - Server routes that field to `PizzaSubscriptionController.pizzaCreated()`.
6. `pizzaCreatedStream() -> Flux<Pizza>`
    - Controller asks publisher for the reactive stream and returns it.
7. `stream ready`
    - Subscription is active; client is now waiting for pushed events.
8. `service emits event`
    - A create/update/delete operation in `PizzaService` publishes to sink.
9. `event item -> next(payload)`
    - Sink emits event, server serializes GraphQL payload, and pushes it to client.
10. `complete or disconnect`
- Client unsubscribes (operation complete) or closes socket (connection ends).

Important behavior:

1. One WebSocket connection can carry multiple GraphQL operations.
2. Subscription data is pushed only after relevant domain events are emitted.
3. If no new events happen, connection stays open and idle.

## Detailed Explanation of the New Classes and Service Changes

### `PizzaSubscriptionEventPublisher`

File: `src/main/java/pro/elevateme/pizzadelight/service/PizzaSubscriptionEventPublisher.java`

What it does:

1. Stores in-memory event channels.
2. Exposes those channels as `Flux` streams.
3. Accepts events from `PizzaService` and emits to subscribers.

Sink configuration:

1. `Sinks.many()` for many emitted items over time.
2. `.multicast()` to send new items to current subscribers.
3. `.onBackpressureBuffer()` to buffer when consumers are slower.

Three sinks exist for clear typing:

1. Created events emit `Pizza`.
2. Updated events emit `Pizza`.
3. Deleted events emit `Long` pizza ID.

`tryEmitNext(...)`:

1. Attempts to emit one item.
2. Returns an emission status.
3. Keeps publisher API simple for this project.

### `PizzaSubscriptionController`

File: `src/main/java/pro/elevateme/pizzadelight/controller/PizzaSubscriptionController.java`

Why a separate controller for subscriptions:

1. Subscriptions are long-lived streams, while queries/mutations are request-response operations.
2. Keeping them separate makes architecture easier to understand and maintain.
3. Subscription controller depends on event streams, not CRUD orchestration logic.
4. This separation keeps class responsibilities focused and avoids controller bloat.

What it does:

1. Declares GraphQL subscription resolvers via `@SubscriptionMapping`.
2. Returns publisher streams directly.
3. Bridges schema fields to reactive event streams.

Method mapping:

1. `pizzaCreated()` -> `Flux<Pizza>`
2. `pizzaUpdated()` -> `Flux<Pizza>`
3. `pizzaDeleted()` -> `Flux<Long>`

Important boundary:

1. It does not modify database state.
2. It only streams events.

### `PizzaService` Changes

File: `src/main/java/pro/elevateme/pizzadelight/service/PizzaService.java`

What changed:

1. Injected `PizzaSubscriptionEventPublisher`.
2. After successful `createPizza`, emits created event.
3. After successful `updatePizza`, emits updated event.
4. After successful `deletePizza`, emits deleted ID event.

Why service layer is correct place:

1. Both REST and GraphQL writes use the same service.
2. Events are emitted consistently regardless of entry point.
3. Emission happens after persistence success, so subscribers get committed changes.

## Core Reactive Terms (Quick Reference)

1. `Publisher`: source of asynchronous data.
2. `Flux<T>`: stream of 0-N items over time.
3. `Sink`: imperative API to push items into a reactive stream.
4. `Sinks.Many<T>`: sink variant for many values.
5. `Hot stream`: stream emits independent of new subscribers.
6. `Backpressure`: flow-control when producer is faster than consumer.

## Key Takeaways

1. Subscriptions provide real-time server push.
2. WebSocket enables long-lived two-way communication needed for that push.
3. `PizzaService` is where domain events are emitted.
4. `PizzaSubscriptionEventPublisher` is the reactive event hub.
5. `PizzaSubscriptionController` exposes those streams to GraphQL subscribers.
