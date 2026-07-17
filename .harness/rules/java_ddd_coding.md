# Java DDD & Spring Modulith Vibe Coding Rules

Strictly follow these minimalist DDD and Spring Modulith rules for all code generation:

## 1. Directory Structure & Boundary Enforcement

Each Bounded Context MUST be treated as an independent Spring Modulith module. Packaged as `com.example.context`. Internal layers MUST flow only inwards: `ui -> application -> domain <- infrastructure`.
Spring Modulith MUST be used to enforce Bounded Context restrictions. Every Bounded Context MUST be represented as a Spring Modulith application module, and module boundaries MUST be verified by architecture tests.

```
com.example.context/                 # Spring Modulith Module Boundary
├── ui/                              # Inbound Adapters (API entrypoint)
│   ├── controller/                  # REST Controllers
│   ├── model/                       # Request/Response HTTP payloads
│   └── assembler/                   # UI request/response assemblers
│
├── application/                     # Use-Case Orchestration
│   ├── service/                     # App Services (Can handle multiple scenarios)
│   ├── dto/                         # Data Transfer Objects for Services
│   ├── assembler/                   # Application DTO/domain assemblers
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
    ├── assembler/                   # Infrastructure/domain assemblers
    ├── mapper/                      # Infrastructure MapStruct mappers
    └── config/                      # Infrastructure Bean Configurations

```

## 2. Naming, Modeling & Data Isolation

- **Domain Models:** Placed in `domain.model`. Must NOT use any suffix (e.g., `Order`). Must be **100% Framework-FREE** (No `@Entity`, No Spring annotations). Contains rich business behaviors.
- **Persistence Entities:** Placed in `infrastructure.persistence.entity`. MUST use the **`PO`** suffix (e.g., `OrderPO`). Anemic data holders with JPA/Jakarta annotations.
- **Application Services:** Placed in `application.service`. MUST NOT include `Application` in the class name. Use names such as `OrderService`, `OrderCommandService`, or `OrderQueryService`; do NOT use names such as `OrderApplicationService`.
- **Data Isolation:** Domain and Application layers must NEVER see, import, or leak `PO` classes.

## 3. MapStruct & Object Mapping Flow

- Type conversions MUST be exposed to callers through singleton assembler classes in the caller's own layer package. Use `ui.assembler` for request/response conversions, `application.assembler` for application DTO/domain conversions, and `infrastructure.assembler` for persistence/domain conversions.
- Assemblers MUST preserve the layer direction rule. `ui` and `application` code MUST NOT import `infrastructure` assemblers or mappers.
- MapStruct mappers MAY live beside their caller-facing assembler when the conversion belongs to `ui` or `application`; persistence mappers that touch `PO` classes MUST live in `infrastructure.mapper`.
- All type conversions MUST delegate to the appropriate assembler/MapStruct method instead of performing ad hoc field copying at call sites.
- **Flow:** Infrastructure repository fetches `PO` $\rightarrow$ MapStruct maps `PO` to `Domain Model` $\rightarrow$ Domain processes logic $\rightarrow$ MapStruct maps mutated `Domain Model` back to `PO` $\rightarrow$ Infrastructure saves `PO`.

## 4. API Documentation & JavaDoc

- **OpenAPI:** All web APIs, including REST controllers and other HTTP entry points, MUST provide OpenAPI documentation. Controller methods MUST be documented with OpenAPI annotations such as `@Operation`, `@Parameter`, `@RequestBody`, and response metadata where applicable.
- **Public Method Comments:** Every public method MUST have JavaDoc/KDoc-style comments. Comments MUST describe the method purpose and include all parameters using `@param`; methods returning values MUST include `@return`, and methods throwing checked or expected domain exceptions MUST include `@throws`.

## 5. Tech Stack & External Access

- **Persistence:** Use **Spring Data JPA** for standard domain persistence. Use **Spring Data JDBC** (or `JdbcTemplate`) for complex read queries. Do NOT use MyBatis.
- **External Integration (Dependency Inversion):** Domain/Application must never call HTTP/RPC clients directly. Define a gateway interface in `domain.repository`, implement it in `infrastructure.gateway`.

## 6. Domain Logic & Helpers

- **Aggregate Root Integrity:** State changes MUST only happen through the Aggregate Root. Inner entities cannot be modified directly from application services.
- **Domain Helpers:** Move heavy calculations, algorithms, or complex multi-entity validations to stateless helper classes inside `domain.service` to keep the core Aggregate Root clean.
- **Private Helpers:** Non-trivial private methods MUST be moved into relevant utility/helper classes in the correct layer (`domain.service`, `application`, `ui`, or `infrastructure`) instead of accumulating hidden procedural logic inside controllers, services, or entities. Keep only small local private methods when they are tightly coupled to the enclosing class and improve readability.

## 7. Annotation-Driven Events & Spring Modulith Communication

- **Domain Production:** Aggregates/Services fire events via a pure Java utility: `DomainEventPublisher.publish(event)`. This utility saves events in a `ThreadLocal` bound to the current virtual thread.
- **Application Trigger:** Application service methods that change business state MUST be explicitly marked with `@Events`.
- **Infrastructure Automation:** An AOP aspect (`DomainEventPublishingAspect`) intercepts `@Events`. On success, it extracts the collected events and broadcasts them via Spring's `ApplicationEventPublisher`.
- **Cross-Context Communication (Spring Modulith):**
- **Intra-Module (Same Context):** Synchronous execution via standard Spring `@EventListener`.
- **Inter-Module (Cross-Context):** MUST use Spring Modulith's **`@ApplicationModuleListener`** for asynchronous, transactional-isolated processing. Spring Modulith's Event Publication Registry will automatically handle event persistence and retries.

## 8. Architecture Verification & Error Handling

- **Modulith Verification:** Write a Spring Modulith transactional verification test (`ApplicationModules.of(...).verify()`) to automatically enforce that no module violates boundary rules or leaks internal layers.
- **Error Handling:** Define domain unchecked exceptions in `domain.exception`. Allow them to bubble up naturally to the `ui` layer, where a unified `@RestControllerAdvice` maps them into user-friendly HTTP REST responses.
