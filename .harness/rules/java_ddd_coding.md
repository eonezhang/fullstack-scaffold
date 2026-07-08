# Java DDD & Spring Modulith Vibe Coding Rules

Strictly follow these minimalist DDD and Spring Modulith rules for all code generation:

## 1. Directory Structure & Boundary Enforcement

Each Bounded Context MUST be treated as an independent Spring Modulith module. Packaged as `com.example.context`. Internal layers MUST flow only inwards: `ui -> application -> domain <- infrastructure`.

```
com.example.context/                 # Spring Modulith Module Boundary
├── ui/                              # Inbound Adapters (API entrypoint)
│   ├── controller/                  # REST Controllers
│   └── model/                       # Request/Response HTTP payloads
│
├── application/                     # Use-Case Orchestration
│   ├── service/                     # App Services (Can handle multiple scenarios)
│   ├── dto/                         # Data Transfer Objects for Services
│   └── listener/                    # Event Subscribers (Local/Cross-Context)
│
├── domain/                          # Pure Core Business Logic (Framework-FREE)
│   ├── model/                       # Pure Aggregates, Entities, and VOs
│   ├── service/                     # Domain Services & Stateless Helpers
│   ├── event/                       # Domain Events (State transitions)
│   ├── exception/                   # Domain business unchecked exceptions
│   └── repository/                  # Repository Interfaces (Ports)
│
└── infrastructure/                  # Outbound Adapters & Tech Stack Impl
    ├── persistence/                 # Database Layer (entity/, jpa/, jdbc/)
    ├── gateway/                     # External Client Impl (Feign, RPC)
    ├── mapper/                      # MapStruct Mappers
    └── config/                      # Infrastructure Bean Configurations

```

## 2. Naming, Modeling & Data Isolation

* **Domain Models:** Placed in `domain.model`. Must NOT use any suffix (e.g., `Order`). Must be **100% Framework-FREE** (No `@Entity`, No Spring annotations). Contains rich business behaviors.
* **Persistence Entities:** Placed in `infrastructure.persistence.entity`. MUST use the **`PO`** suffix (e.g., `OrderPO`). Anemic data holders with JPA/Jakarta annotations.
* **Data Isolation:** Domain and Application layers must NEVER see, import, or leak `PO` classes.

## 3. MapStruct & Object Mapping Flow

* All MapStruct mappers MUST reside in `infrastructure.mapper`.
* **Flow:** Infrastructure repository fetches `PO` $\rightarrow$ MapStruct maps `PO` to `Domain Model` $\rightarrow$ Domain processes logic $\rightarrow$ MapStruct maps mutated `Domain Model` back to `PO` $\rightarrow$ Infrastructure saves `PO`.

## 4. Tech Stack & External Access

* **Persistence:** Use **Spring Data JPA** for standard domain persistence. Use **Spring Data JDBC** (or `JdbcTemplate`) for complex read queries. Do NOT use MyBatis.
* **External Integration (Dependency Inversion):** Domain/Application must never call HTTP/RPC clients directly. Define a gateway interface in `domain.repository`, implement it in `infrastructure.gateway`.

## 5. Domain Logic & Helpers

* **Aggregate Root Integrity:** State changes MUST only happen through the Aggregate Root. Inner entities cannot be modified directly from application services.
* **Domain Helpers:** Move heavy calculations, algorithms, or complex multi-entity validations to stateless helper classes inside `domain.service` to keep the core Aggregate Root clean.

## 6. Annotation-Driven Events & Spring Modulith Communication

* **Domain Production:** Aggregates/Services fire events via a pure Java utility: `DomainEventPublisher.publish(event)`. This utility saves events in a `ThreadLocal` bound to the current virtual thread.
* **Application Trigger:** Application service methods that change business state MUST be explicitly marked with `@Events`.
* **Infrastructure Automation:** An AOP aspect (`DomainEventPublishingAspect`) intercepts `@Events`. On success, it extracts the collected events and broadcasts them via Spring's `ApplicationEventPublisher`.
* **Cross-Context Communication (Spring Modulith):**
* **Intra-Module (Same Context):** Synchronous execution via standard Spring `@EventListener`.
* **Inter-Module (Cross-Context):** MUST use Spring Modulith's **`@ApplicationModuleListener`** for asynchronous, transactional-isolated processing. Spring Modulith's Event Publication Registry will automatically handle event persistence and retries.

## 7. Architecture Verification & Error Handling

* **Modulith Verification:** Write a Spring Modulith transactional verification test (`ApplicationModules.of(...).verify()`) to automatically enforce that no module violates boundary rules or leaks internal layers.
* **Error Handling:** Define domain unchecked exceptions in `domain.exception`. Allow them to bubble up naturally to the `ui` layer, where a unified `@RestControllerAdvice` maps them into user-friendly HTTP REST responses.