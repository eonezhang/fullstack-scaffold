# Database Design Constraints (PostgreSQL)

You must strictly follow these rules for all database schemas and DDL generation:

## 1. Naming Conventions & Comments
- **Table Names:** MUST be plural (e.g., `app_permissions`, `users`).
- **Casing:** All tables, columns, and constraints MUST use `snake_case`.
- **Constraint Names:** Explicitly name constraints using these formats:
  - Primary Key: `pk_<table_name>`
  - Unique Key: `uk_<table_name>_<columns>`
- **No Physical Foreign Keys:** Do NOT generate any physical foreign key constraints (`references` or `fk_...`). Relational fields should just be normal columns (e.g., `user_id bigint`).
- **Documentation:** Every table and column MUST include an explicit SQL `comment on` statement explaining its purpose.

## 2. Primary Key & Optimistic Locking
- **Primary Key:** The PK column MUST be named `id` and typed as `bigint` (maps to Java `Long`). Do NOT use `identity`, `serial`, or any database-side generation; IDs are handled by the application.
- **Concurrency:** Every table MUST include a `version` column typed as `bigint not null default 0` for optimistic locking.

## 3. Date, Time & Standard Audit Columns
- **DateTime Type:** All date and time fields MUST use `timestamptz` explicitly (do NOT use `timestamp with time zone` or `timestamp`).
- **Audit Columns:** Every business table MUST include these exact four audit columns:
  - `created_at` (`timestamptz not null`)
  - `created_by` (`bigint not null`)
  - `updated_at` (`timestamptz not null`)
  - `updated_by` (`bigint not null`)