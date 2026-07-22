## Agent Core Workflow Instructions

1. **Pre-flight Check (Rule Activation):**
   - Before executing ANY user request or generating code, scan the user query and affected file paths for keywords listed in the `Rules Mapping & Activation Trigger` table.
   - If a match is found (e.g., user mentions "Bounded Context", "Domain Event", "Modulith", or modifies files within a Java backend structure), you MUST internally load and inject the content of `.harness/rules/java_ddd_modulith.md` into your current runtime context as a top-priority system prompt.
2. **Post-change Verification:**
   - After applying code changes, run `./gradlew startupSmokeTest` to ensure no breaking changes were introduced to existing startup behavior.

## Java Quality Rules

- Java tests: obey Checkstyle `DeclarationOrderCheck`. No package-visible/protected field after `private`; prevents `Variable access definition in wrong order`.
- Empty Java `record` bodies must be `{ }`, not `{}`; prevents Checkstyle `WhitespaceAround`.
- Shared test fixtures (`HttpClient`, `Pattern`, Testcontainers `@Container`) use `private static final` unless framework needs wider visibility. Verify field order before finishing generated tests.
- DTOs/records with mutable collections (`Set`, `List`, `Map`) must defensive-copy in constructors and accessors. Never store/return mutable collection refs directly.
- JPA entities: no direct mutable collection getter. Return immutable copy/view; mutate through setters or dedicated add/remove methods.
- SpotBugs `EI_EXPOSE_REP2` on Spring controller/service constructor injection = likely DI false positive. Use narrow SpotBugs exclusion; do not weaken DTO/entity encapsulation.
- SpotBugs format strings: when using `String.formatted(...)` with text blocks, use `%n` plus line-continuation escapes, not raw newlines; prevents `VA_FORMAT_STRING_USES_NEWLINE`.
- PMD `LooseCoupling`: declare locals/fields/returns as interfaces (`Set`, `List`, `Map`) where possible; instantiate concrete types only on right side.
- PMD tests: avoid repeated path/string literals; extract constants. Keep each test method under assert limit by extracting assertion helpers.
- Spotless is authoritative for Java import order and wrapping. Run/follow `spotlessJava` output before final result.
- Testcontainers PostgreSQL here: import `org.testcontainers.postgresql.PostgreSQLContainer`, not `org.testcontainers.containers.PostgreSQLContainer`.
- Testcontainers PostgreSQL here: use `postgres:16-alpine`; do not use `postgres:17-alpine` unless user asks version change.
- For JPA entities using Snowflake IDs, inherit from `AbstractSnowflakeJpaEntity` (or `AbstractSnowflakeAuditedPO` for audited POs) instead of declaring `@Id` and `@SnowflakeId` manually. For bounded context POs mapping from domain models, ensure the ID field is annotated with `@Id` and `@SnowflakeId` to support both pre-assigned and automatic ID generation.
- If generated code violates these rules, fix before presenting result.

## Rules Mapping & Activation Trigger

| Rule | Path | Activation Triggers (Keywords / Context) | Notes |
|:---|:---|:---|:---|
| **Database Design Rule** | `.harness/rules/database_design.md` | `DDL`, `create table`, `PostgreSQL`, `database schema` | Activated when designing or revising database tables. |
| **Java DDD & Modulith Rule** | `.harness/rules/java_ddd_coding.md` | `DDD`, `Domain-Driven Design`, `Bounded Context`, `Aggregate Root`, `Domain Event`, `Spring Modulith`, `ApplicationModuleListener`, `@Events`, `MapStruct` | **Mandatory** when generating any backend Java code, module folder structures, or handling cross-context communications. |
