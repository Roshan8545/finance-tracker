# FinTrack — Industry-Level Personal Finance Management Platform

## 1. High-Level Architecture Overview

FinTrack is engineered as a secure, multi-tenant (user-isolated), cloud-ready financial management system. It separates the presentation tier (Single Page Application in React/TypeScript) from a strictly partitioned, transactional REST backend (Spring Boot 3.3 / Java 21) backed by PostgreSQL 16.

```
+-------------------------------------------------------------------------+
|                        Client Tier (Vite / React 18)                   |
|  - React Router v6, Tailwind CSS, TanStack Query, React Hook Form + Zod  |
|  - Financial Analytics & Visualizations via Recharts                    |
|  - Token auto-refresh interceptors, Protected Route Guards              |
+------------------------------------+------------------------------------+
                                     | HTTPS / JSON (Bearer JWT)
                                     v
+-------------------------------------------------------------------------+
|                    API Security & Filter Chain Layer                   |
|  - JwtAuthenticationFilter (jjwt 0.12.x, RS256/HMAC-SHA512)            |
|  - Rate Limiting / Security Headers (OWASP recommendations)             |
|  - Global RestControllerAdvice Exception Boundary (RFC 7807 Problem)    |
+------------------------------------+------------------------------------+
                                     |
                                     v
+-------------------------------------------------------------------------+
|                 Application / Business Service Layer                    |
|  - Strict Service-Layer User Boundary Isolation (user_id validation)    |
|  - Financial Precision: BigDecimal (Round half-up, scale 4 / 2)         |
|  - Subsystems:                                                          |
|    * Core Ledger Engine (Double-entry consistent balances & transfers)  |
|    * Budget Monitoring & Threshold Evaluation Engine                    |
|    * Scheduled Idempotent Recurring Payment Processor                   |
|    * Financial Analytics & Net-Worth Aggregator                         |
|    * Export Pipelines (OpenCSV, OpenPDF)                                |
|    * Async Security & Audit Logging (Spring Events / Transactions)      |
+------------------------------------+------------------------------------+
                                     | Spring Data JPA / Hibernate 6
                                     v
+-------------------------------------------------------------------------+
|                        Data Tier (PostgreSQL 16)                        |
|  - Flyway-managed schema migrations                                     |
|  - Compound indexing on (user_id, transaction_date, category_id)        |
|  - Referential integrity via Foreign Keys and Check Constraints         |
|  - Audit trail & immutable transaction ledger                           |
+-------------------------------------------------------------------------+
```

---

## 2. Security Architecture & User Isolation Model

1. **Authentication:**
   - Stateless JWT authentication with short-lived access tokens (15 minutes) and rotating, revocable refresh tokens stored as secure hashes in the database.
   - Passwords salted and hashed with BCrypt (strength 12).
2. **Authorization & Multi-Tenancy:**
   - Role-Based Access Control (`ROLE_USER`, `ROLE_ADMIN`).
   - Every financial entity (`Account`, `Transaction`, `Budget`, `SavingsGoal`, `RecurringTransaction`, `Notification`) has an explicit `user_id` foreign key.
   - **Service-Level Defense-in-Depth:** In addition to Spring Security `@PreAuthorize`, every service method loads entities by composite key `(id, authenticatedUserId)` or verifies ownership before mutating/reading. Cross-tenant access attempts immediately trigger `ResourceNotFoundException` or `AccessDeniedException` and generate an `AuditLog` entry.
3. **Monetary Precision Rules:**
   - All amounts represented as `BigDecimal` with database storage as `NUMERIC(19, 4)`.
   - Zero tolerance for floating point rounding errors (`double`/`float` strictly forbidden).
   - Multi-currency support tracked via ISO 4217 three-letter currency codes (e.g. `USD`, `INR`, `EUR`) associated with each account. Transfers between differing currencies require explicit exchange-rate metadata.

---

## 3. Database Entity-Relationship (ER) Model

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS : "issues"
    USERS ||--o{ USER_ROLES : "assigned"
    ROLES ||--o{ USER_ROLES : "maps to"
    USERS ||--o{ ACCOUNTS : "owns"
    USERS ||--o{ CATEGORIES : "creates custom"
    USERS ||--o{ TRANSACTIONS : "records"
    ACCOUNTS ||--o{ TRANSACTIONS : "debits/credits"
    CATEGORIES ||--o{ TRANSACTIONS : "classifies"
    USERS ||--o{ BUDGETS : "defines"
    CATEGORIES ||--o{ BUDGETS : "tracked by"
    USERS ||--o{ SAVINGS_GOALS : "targets"
    SAVINGS_GOALS ||--o{ GOAL_CONTRIBUTIONS : "receives"
    USERS ||--o{ RECURRING_TRANSACTIONS : "schedules"
    ACCOUNTS ||--o{ RECURRING_TRANSACTIONS : "sources"
    CATEGORIES ||--o{ RECURRING_TRANSACTIONS : "categorizes"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ AUDIT_LOGS : "triggers"

    USERS {
        UUID id PK
        VARCHAR(100) email UK
        VARCHAR(255) password_hash
        VARCHAR(100) full_name
        VARCHAR(20) phone
        VARCHAR(255) profile_image_url
        VARCHAR(3) currency "ISO 4217 default"
        VARCHAR(50) country
        VARCHAR(50) timezone
        BOOLEAN is_enabled
        BOOLEAN is_locked
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    ROLES {
        UUID id PK
        VARCHAR(50) name UK "ROLE_USER, ROLE_ADMIN"
    }

    USER_ROLES {
        UUID user_id PK,FK
        UUID role_id PK,FK
    }

    REFRESH_TOKENS {
        UUID id PK
        UUID user_id FK
        VARCHAR(255) token_hash UK
        TIMESTAMP expires_at
        BOOLEAN revoked
        TIMESTAMP created_at
    }

    ACCOUNTS {
        UUID id PK
        UUID user_id FK
        VARCHAR(100) name
        VARCHAR(30) account_type "CASH, BANK, SAVINGS, CREDIT_CARD, DIGITAL_WALLET, INVESTMENT"
        NUMERIC(19,4) current_balance
        VARCHAR(3) currency "ISO 4217"
        VARCHAR(100) institution_name
        VARCHAR(20) status "ACTIVE, ARCHIVED, CLOSED"
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    CATEGORIES {
        UUID id PK
        UUID user_id FK "NULLABLE for System Defaults"
        VARCHAR(50) name
        VARCHAR(20) type "INCOME, EXPENSE"
        VARCHAR(50) icon
        VARCHAR(7) color_hex
        BOOLEAN is_system_default
        TIMESTAMP created_at
    }

    TRANSACTIONS {
        UUID id PK
        UUID user_id FK
        UUID account_id FK
        UUID category_id FK "NULLABLE"
        UUID target_account_id FK "NULLABLE for Transfers"
        NUMERIC(19,4) amount
        VARCHAR(20) type "INCOME, EXPENSE, TRANSFER"
        VARCHAR(255) description
        TIMESTAMP transaction_date
        VARCHAR(30) payment_method "CASH, DEBIT_CARD, CREDIT_CARD, UPI, NET_BANKING, OTHER"
        TEXT notes
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    BUDGETS {
        UUID id PK
        UUID user_id FK
        UUID category_id FK
        INT period_month "1-12"
        INT period_year "e.g. 2026"
        NUMERIC(19,4) amount
        INT alert_threshold_percentage "Default 80"
        BOOLEAN is_active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    SAVINGS_GOALS {
        UUID id PK
        UUID user_id FK
        VARCHAR(100) name
        NUMERIC(19,4) target_amount
        NUMERIC(19,4) current_amount
        DATE target_date
        VARCHAR(20) status "IN_PROGRESS, COMPLETED, CANCELLED"
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    GOAL_CONTRIBUTIONS {
        UUID id PK
        UUID goal_id FK
        UUID user_id FK
        UUID transaction_id FK "NULLABLE"
        NUMERIC(19,4) amount
        TIMESTAMP contribution_date
        VARCHAR(255) notes
        TIMESTAMP created_at
    }

    RECURRING_TRANSACTIONS {
        UUID id PK
        UUID user_id FK
        UUID account_id FK
        UUID category_id FK
        NUMERIC(19,4) amount
        VARCHAR(20) type "INCOME, EXPENSE"
        VARCHAR(20) frequency "DAILY, WEEKLY, MONTHLY, YEARLY"
        DATE start_date
        DATE next_run_date
        DATE end_date "NULLABLE"
        BOOLEAN is_active
        TIMESTAMP last_processed_at
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    NOTIFICATIONS {
        UUID id PK
        UUID user_id FK
        VARCHAR(150) title
        TEXT message
        VARCHAR(30) type "BUDGET_WARNING, BUDGET_EXCEEDED, RECURRING_DUE, GOAL_REACHED, SECURITY"
        BOOLEAN is_read
        UUID reference_id "NULLABLE"
        TIMESTAMP created_at
    }

    AUDIT_LOGS {
        UUID id PK
        UUID user_id FK "NULLABLE for anonymous auth failures"
        VARCHAR(50) action "LOGIN_SUCCESS, FAILED_LOGIN, CREATE_TRANSACTION, PASSWORD_CHANGE, etc."
        VARCHAR(50) entity_type
        VARCHAR(100) entity_id
        VARCHAR(45) ip_address
        VARCHAR(255) user_agent
        TEXT details
        VARCHAR(20) status "SUCCESS, FAILURE"
        TIMESTAMP created_at
    }
```
