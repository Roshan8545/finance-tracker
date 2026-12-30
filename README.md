# FinTrack — Production-Grade Personal Finance Management Platform

[![CI Pipeline](https://github.com/Roshan8545/finance-tracker/actions/workflows/ci.yml/badge.svg)](https://github.com/Roshan8545/finance-tracker/actions)
[![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java 21](https://img.shields.io/badge/Java-21%20LTS-orange.svg)](https://www.oracle.com/java/)
[![React 18](https://img.shields.io/badge/React-18.3.1-blue.svg)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.5-blue.svg)](https://www.typescriptlang.org/)
[![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)
[![Flyway Migrations](https://img.shields.io/badge/Flyway-10-red.svg)](https://flywaydb.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**FinTrack** is an enterprise-grade Personal Finance Management Platform engineered with a strict multi-tenant isolation model, double-entry consistent ledger principles, automated recurring transaction engines, threshold-driven budget alerts, dynamic financial health score calculations, and multi-format reporting (CSV, PDF).

### Live Demo
- **Frontend (Vercel):** https://finance-tracker-theta-fawn-68.vercel.app
- **Backend API (Render + PostgreSQL 16):** https://fintrack-backend-mepx.onrender.com/api/v1
- **Health Check (Actuator):** https://fintrack-backend-mepx.onrender.com/api/v1/actuator/health
- **Swagger UI:** https://fintrack-backend-mepx.onrender.com/api/v1/swagger-ui/index.html

> *Note: Backend runs on Render Free Tier — first request after inactivity may take ~40–60 seconds to wake up.*

---

## 1. Architectural Blueprint & Core Principles

```
C:\Users\rk295\OneDrive\Desktop\fintrack
├── backend/
│   ├── src/main/java/com/fintrack/
│   │   ├── config/             # Spring Security 6, OpenAPI 3, WebMvc, Auditing
│   │   ├── controller/         # REST Controllers (10 Modules, RFC 7807 Error Handlers)
│   │   ├── dto/                # Request/Response DTOs with Jakarta validation
│   │   ├── entity/             # 12 JPA Entities (Pure Java, UUID PKs, Soft-Deletes)
│   │   ├── entity/enums/       # 10 Type-safe financial domain enums
│   │   ├── exception/          # Domain exceptions & RFC 7807 GlobalExceptionHandler
│   │   ├── mapper/             # Entity <-> DTO bidirectional mappers
│   │   ├── repository/         # Spring Data JPA repositories with tenant boundaries
│   │   ├── scheduler/          # Nightly cron recurring transaction batch engine
│   │   ├── security/           # JWT (HMAC-SHA512), UserDetails, Auth Token Filters
│   │   ├── service/            # Business service contracts
│   │   │   └── impl/           # Business implementations enforcing tenant isolation
│   │   ├── specification/      # Dynamic multi-criteria JPA Predicates
│   │   └── util/               # BigDecimal scale 4/2 financial arithmetic helpers
│   ├── src/main/resources/
│   │   ├── db/migration/       # 4 Flyway versioned SQL migrations (V1 to V4)
│   │   ├── application.yml     # Core Spring configuration
│   │   └── application-dev.yml # Local development configuration
│   └── src/test/java/          # 72 Unit & WebMvc tests (Services, Controllers, Security)
├── frontend/
│   ├── src/
│   │   ├── App.tsx             # FinTrack Executive Dashboard & module views
│   │   ├── main.tsx            # React 18 root entrypoint
│   │   └── index.css           # Tailwind CSS styles & typography
│   ├── index.html              # HTML5 entrypoint with Inter font
│   ├── vite.config.ts          # Vite build pipeline with API proxy
│   └── tailwind.config.js      # Tailwind CSS configuration
├── docs/
│   └── architecture_and_er.md  # 13-table Entity Relationship Diagram & Architecture
├── docker-compose.yml          # Multi-container orchestration (PostgreSQL, Backend, Frontend)
├── .env.example                # Environment variables template
└── README.md                   # System documentation & API reference
```

### Core Architectural Guarantees
1. **Zero Double/Float Floating Point Representation:** All currency values are strictly modeled using `java.math.BigDecimal` (scale 4 in database storage, scale 2 for display, half-up rounding) to prevent IEEE-754 precision loss.
2. **Strict Multi-Tenant Isolation:** Every query and mutation is scoped to the authenticated user ID (`findByIdAndUserId`), guaranteeing that cross-tenant access returns an immediate HTTP 404 or 403.
3. **Double-Entry Consistency Engine:** Money movements (income, expense, transfer) update account balances atomically inside Spring `@Transactional` blocks. Transaction edits and deletions automatically reverse previous ledger postings before applying new ones.
4. **Idempotent Automation:** Recurring transactions are processed by a nightly scheduler with timestamp checkpoints to ensure transactions are never posted twice.
5. **RFC 7807 Standardized Errors:** All validation failures, not-found conditions, and business violations produce uniform `ProblemDetail` JSON responses with machine-readable codes and field-level error arrays.

---

## 2. Database Schema (13 Tables, 4 Flyway Migrations)

Flyway manages migrations automatically at startup:
- `V1__init_core_schema.sql`: `users`, `roles`, `user_roles`, `refresh_tokens`, `accounts`, `categories`, `transactions`.
- `V2__planning_and_automation.sql`: `budgets`, `savings_goals`, `goal_contributions`, `recurring_transactions`.
- `V3__notifications_and_audit.sql`: `notifications`, `audit_logs`.
- `V4__seed_default_categories_and_roles.sql`: Standard roles (`ROLE_USER`, `ROLE_ADMIN`) and 13 essential income/expense categories.

```mermaid
erDiagram
    users ||--o{ user_roles : has
    roles ||--o{ user_roles : grants
    users ||--o{ refresh_tokens : owns
    users ||--o{ accounts : owns
    users ||--o{ categories : customizes
    users ||--o{ transactions : records
    accounts ||--o{ transactions : logs
    categories ||--o{ transactions : categorizes
    users ||--o{ budgets : sets
    categories ||--o{ budgets : tracks
    users ||--o{ savings_goals : targets
    savings_goals ||--o{ goal_contributions : receives
    accounts ||--o{ goal_contributions : funds
    users ||--o{ recurring_transactions : automates
    users ||--o{ notifications : receives
    users ||--o{ audit_logs : generates
```

---

## 3. Quick Start & Execution Guide

### Prerequisites
- **JDK 21+** (compatible with JDK 21 LTS through JDK 25)
- **Node.js 20+** & **npm 10+**
- **Docker & Docker Compose** (optional for containerized setup)

### Option A: Run via Docker Compose (Recommended)
```bash
# 1. Copy environment variables
cp .env.example .env

# 2. Build and launch PostgreSQL, Backend, and Frontend containers
docker compose up --build -d

# 3. Access applications:
# - Frontend Application: http://localhost:80
# - Backend API:         http://localhost:8080/api/v1
# - Swagger UI:          http://localhost:8080/api/v1/swagger-ui/index.html
```

### Option B: Run Locally on Host Machine

#### 1. Start PostgreSQL
Ensure PostgreSQL is running locally on port 5432 with database `fintrack`.

#### 2. Run Backend
```bash
cd backend
./mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
```
Backend will start on `http://localhost:8080`. Flyway will run all migrations automatically.

#### 3. Run Frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend will be available on `http://localhost:5173` with hot module reloading and API proxying configured.

---

## 4. Complete REST API Reference & cURL Samples

### 4.1 Authentication (`/api/v1/auth`)

#### User Registration
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Alex",
    "lastName": "Morgan",
    "email": "alex.morgan@example.com",
    "password": "SecurePassword123!"
  }'
```

#### User Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "alex.morgan@example.com",
    "password": "SecurePassword123!"
  }'
```
*Returns JWT access token (valid 15m) and refresh token (valid 7d).*

---

### 4.2 Accounts Management (`/api/v1/accounts`)

#### Create Bank / Wallet Account
```bash
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Main Checking Account",
    "accountType": "CHECKING",
    "currency": "USD",
    "initialBalance": 5000.00
  }'
```

#### List All User Accounts
```bash
curl -X GET http://localhost:8080/api/v1/accounts \
  -H "Authorization: Bearer <TOKEN>"
```

---

### 4.3 Transactions & Double-Entry Ledger (`/api/v1/transactions`)

#### Record an Expense
```bash
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "<ACCOUNT_UUID>",
    "categoryId": "<CATEGORY_UUID>",
    "type": "EXPENSE",
    "amount": 142.50,
    "transactionDate": "2026-09-05T18:30:00Z",
    "description": "Weekly grocery restocking",
    "notes": "Trader Joes organic goods"
  }'
```

#### Inter-Account Transfer (Atomic Double-Entry)
```bash
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "<SOURCE_ACCOUNT_UUID>",
    "destinationAccountId": "<DESTINATION_ACCOUNT_UUID>",
    "type": "TRANSFER",
    "amount": 500.00,
    "transactionDate": "2026-09-05T19:00:00Z",
    "description": "Monthly transfer to savings"
  }'
```

#### Dynamic Filtered Transaction Search
```bash
curl -X GET "http://localhost:8080/api/v1/transactions?startDate=2026-09-01T00:00:00Z&endDate=2026-09-30T23:59:59Z&minAmount=50&maxAmount=1000&type=EXPENSE&page=0&size=20" \
  -H "Authorization: Bearer <TOKEN>"
```

---

### 4.4 Budgets & Threshold Alerting (`/api/v1/budgets`)

#### Create Category Budget
```bash
curl -X POST http://localhost:8080/api/v1/budgets \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "categoryId": "<CATEGORY_UUID>",
    "monthlyLimit": 600.00,
    "year": 2026,
    "month": 9,
    "alertThreshold": 80.00
  }'
```

#### Get Current Month Budget Status & Progress
```bash
curl -X GET "http://localhost:8080/api/v1/budgets/status?year=2026&month=9" \
  -H "Authorization: Bearer <TOKEN>"
```

---

### 4.5 Savings Goals & Direct Funding (`/api/v1/goals`)

#### Create Savings Goal
```bash
curl -X POST http://localhost:8080/api/v1/goals \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Emergency Fund 2026",
    "targetAmount": 15000.00,
    "targetDate": "2026-12-31"
  }'
```

#### Contribute Funds from Account to Goal
```bash
curl -X POST http://localhost:8080/api/v1/goals/<GOAL_UUID>/contribute \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "<ACCOUNT_UUID>",
    "amount": 500.00,
    "notes": "Bi-weekly paycheck contribution"
  }'
```

---

### 4.6 Recurring Transactions Automation (`/api/v1/recurring`)

#### Create Scheduled Recurring Payment
```bash
curl -X POST http://localhost:8080/api/v1/recurring \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "<ACCOUNT_UUID>",
    "categoryId": "<CATEGORY_UUID>",
    "type": "EXPENSE",
    "amount": 89.99,
    "frequency": "MONTHLY",
    "startDate": "2026-09-01",
    "nextDueDate": "2026-10-01",
    "description": "High-speed Fiber Internet"
  }'
```

---

### 4.7 Financial Analytics & Health Scoring (`/api/v1/analytics`)

#### Executive Dashboard Summary
```bash
curl -X GET http://localhost:8080/api/v1/analytics/dashboard \
  -H "Authorization: Bearer <TOKEN>"
```
*Returns total assets, liabilities, net worth, monthly income, monthly expenses, savings rate, and unread notification counts.*

#### 6-Month Cash Flow History
```bash
curl -X GET http://localhost:8080/api/v1/analytics/cash-flow?months=6 \
  -H "Authorization: Bearer <TOKEN>"
```

#### 4-Pillar Financial Health Score (0–100)
```bash
curl -X GET http://localhost:8080/api/v1/analytics/health-score \
  -H "Authorization: Bearer <TOKEN>"
```
*Evaluates Savings Rate (30 pts), Debt-to-Income (25 pts), Budget Adherence (25 pts), and Emergency Fund Coverage (20 pts).*

---

### 4.8 In-App Notifications (`/api/v1/notifications`)

#### Get Notifications Inbox (Paginated)
```bash
curl -X GET "http://localhost:8080/api/v1/notifications?page=0&size=20" \
  -H "Authorization: Bearer <TOKEN>"
```

#### Get Unread Count Badge
```bash
curl -X GET http://localhost:8080/api/v1/notifications/unread-count \
  -H "Authorization: Bearer <TOKEN>"
```

#### Mark All Notifications as Read
```bash
curl -X PATCH http://localhost:8080/api/v1/notifications/read-all \
  -H "Authorization: Bearer <TOKEN>"
```

---

### 4.9 Reports, Export & Import Engine (`/api/v1/reports` & `/api/v1/transactions/import/csv`)

#### Stream Filtered Transactions as CSV
```bash
curl -X GET "http://localhost:8080/api/v1/reports/transactions/csv?startDate=2026-09-01T00:00:00Z&endDate=2026-09-30T23:59:59Z" \
  -H "Authorization: Bearer <TOKEN>" \
  -o transactions_september_2026.csv
```

#### Generate PDF Bank Account Statement
```bash
curl -X GET "http://localhost:8080/api/v1/reports/statement/pdf?accountId=<ACCOUNT_UUID>&startDate=2026-08-01T00:00:00Z&endDate=2026-08-31T23:59:59Z" \
  -H "Authorization: Bearer <TOKEN>" \
  -o account_statement.pdf
```

#### Generate Monthly Financial Performance PDF
```bash
curl -X GET "http://localhost:8080/api/v1/reports/monthly-summary/pdf?year=2026&month=9" \
  -H "Authorization: Bearer <TOKEN>" \
  -o monthly_summary_2026_09.pdf
```

#### Import Transactions CSV (with duplicate detection)
```bash
curl -X POST "http://localhost:8080/api/v1/transactions/import/csv?accountId=<ACCOUNT_UUID>" \
  -H "Authorization: Bearer <TOKEN>" \
  -F "file=@transactions.csv"
```

#### Health Check (Actuator)
```bash
curl http://localhost:8080/api/v1/actuator/health
```

---

## 5. Verification & Testing Suite

### Backend Test Execution
The platform includes **72 comprehensive unit and WebMvc tests** covering service business logic, transactional double-entry ledger updates, recurring engine idempotency, financial health calculations, CSV/PDF streaming, and security token validations.

```bash
cd backend
./mvnw clean test
```

#### Test Suite Summary
| Test Class | Category | Tests Run | Result |
| :--- | :--- | :---: | :---: |
| `MoneyUtilsTest` | Domain Math (Scale 4/2) | 14 | PASSED |
| `NotificationServiceTest` | Notification Delivery & Bulk Operations | 8 | PASSED |
| `TransactionServiceTest` | Double-Entry Atomic Ledger Engine | 5 | PASSED |
| `BudgetServiceTest` | Budget Creation & Threshold Alerting | 4 | PASSED |
| `SavingsGoalServiceTest` | Savings Goals & Direct Account Contributions | 4 | PASSED |
| `AnalyticsServiceTest` | Cash Flow & 4-Pillar Health Score | 4 | PASSED |
| `EntityValidationTest` | Jakarta Bean Validation Constraints | 4 | PASSED |
| `AccountServiceTest` | Account Archival & Balance Tracking | 3 | PASSED |
| `RecurringTransactionServiceTest` | Batch Scheduler & Next Due Date Advancement | 3 | PASSED |
| `ReportServiceTest` | OpenCSV & OpenPDF Document Generation | 3 | PASSED |
| `JwtTokenProviderTest` | HMAC-SHA512 Generation & Claims Extraction | 3 | PASSED |
| `TransactionControllerTest` | WebMvc Transaction REST Endpoints | 4 | PASSED |
| `AccountControllerTest` | WebMvc Account REST Endpoints | 4 | PASSED |
| `BudgetControllerTest` | WebMvc Budget Status & REST Endpoints | 4 | PASSED |
| `AnalyticsControllerTest` | WebMvc Analytics Aggregation Endpoints | 4 | PASSED |
| `ReportControllerTest` | WebMvc CSV & PDF Export Endpoints | 4 | PASSED |
| `AuthControllerTest` | WebMvc User Authentication Endpoints | 1 | PASSED |
| **Total Test Suite** | **Unit, Security, WebMvc** | **72** | **100% SUCCESS** |

---

## 6. Security Architecture
- **Stateless Session Management:** No server-side HTTP session state (`SessionCreationPolicy.STATELESS`).
- **Cryptographic Hashing:** User passwords hashed using BCrypt at cost factor 12.
- **HMAC-SHA512 JWT:** Tokens signed with a 512-bit key, validating expiration, clock skew, and signature tampering.
- **Role-Based Authorization:** Endpoints guarded with `@PreAuthorize("hasRole('USER')")` and custom tenant isolation checks.
- **CORS Defense:** Strict origin filtering configurable per deployment environment.
- **Auth Rate Limiting:** Sliding-window filter (`AuthRateLimitFilter`) protects `/auth/login`, `/auth/register`, and `/auth/forgot-password` with HTTP `429` + `Retry-After`.
- **Automatic Token Rotation:** Frontend API client intercepts `401` responses, rotates refresh tokens automatically, and queues concurrent requests safely.

---

## 7. Cloud Deployment Guide (Render + Vercel)

### Backend + PostgreSQL (Render)
1. Push this repository to GitHub (already includes `render.yaml` and `backend/Dockerfile`).
2. In **Render Dashboard** → **New** → **Blueprint** → select `Roshan8545/finance-tracker`.
3. Set the two `sync: false` secrets:
   - `JWT_SECRET`: Base64-encoded random 64-byte string (`openssl rand -base64 64`)
   - `CORS_ALLOWED_ORIGINS`: your Vercel frontend URL (e.g. `https://your-fintrack.vercel.app`)
4. Render provisions PostgreSQL 16 + Spring Boot backend automatically and checks `/api/v1/actuator/health`.

### Frontend (Vercel)
1. In **Vercel** → **Add New Project** → import `Roshan8545/finance-tracker`.
2. Set **Root Directory** to `frontend` (uses `frontend/vercel.json` for SPA routing & security headers).
3. Add Environment Variable:
   - `VITE_API_BASE_URL=https://<your-render-backend>.onrender.com/api/v1`
4. Deploy and copy the live Vercel URL back into Render's `CORS_ALLOWED_ORIGINS`.
