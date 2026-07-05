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
- If generated code violates these rules, fix before presenting result.
