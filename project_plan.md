# FinLedger — Project Plan & Architecture

## Overview
FinLedger is a financial transaction ledger and reconciliation engine designed to demonstrate enterprise-grade patterns used in Fiserv-style financial software. It provides a RESTful API for managing accounts, processing transactions, and running automated reconciliation.

## Architecture

### Layered Architecture
```
┌──────────────────────────────────┐
│        REST Controllers          │  ← HTTP endpoints, validation
├──────────────────────────────────┤
│         Service Layer            │  ← Business logic, transactions
├──────────────────────────────────┤
│        Repository Layer          │  ← Spring Data JPA
├──────────────────────────────────┤
│     Database (H2 / Oracle)       │  ← Persistence
└──────────────────────────────────┘
```

### Security Architecture
```
Request → JwtAuthFilter → SecurityContext → Controller
                ↑
          JwtUtil (HMAC-SHA256)
```

### Reconciliation Flow
```
Scheduled/Manual Trigger
    → Fetch all POSTED transactions in period
    → Group by account
    → Sum debits and credits per account
    → Compare calculated balance vs stored balance
    → Flag discrepancies (threshold: $0.01)
    → Mark matched transactions as RECONCILED
    → Generate ReconciliationReport
    → Audit log entry
```

## Technology Decisions

| Decision | Choice | Rationale |
|----------|--------|-----------|
| Language | Java 17 | LTS, modern features (records, sealed classes), Fiserv standard |
| Framework | Spring Boot 3.2.5 | Industry standard, auto-configuration, production-ready |
| Database (dev) | H2 MODE=Oracle | Zero-install, Oracle SQL compatibility |
| Database (prod) | Oracle 19c | Fiserv standard RDBMS |
| Auth | JWT + HMAC-SHA256 | Stateless, scalable, no session storage |
| API Docs | springdoc-openapi | Auto-generated Swagger UI |
| CSV Export | OpenCSV | Robust CSV handling with bean mapping |
| Build | Maven | Standard in enterprise Java |

## Data Model

### Entity Relationships
```
AppUser (1) ──── (*) AuditLog
Account (1) ──── (*) Transaction
ReconciliationReport (standalone)
```

### Tables
- **app_user** — system users with BCrypt passwords and roles
- **account** — financial accounts (CHECKING, SAVINGS, CREDIT)
- **transaction** — individual debit/credit entries linked to accounts
- **reconciliation_report** — results of balance reconciliation runs
- **audit_log** — immutable log of all data mutations

## API Design

### Authentication
- POST `/api/auth/register` — create user account
- POST `/api/auth/login` — authenticate and receive JWT

### Accounts
- GET `/api/accounts` — list all accounts (paginated)
- POST `/api/accounts` — create new account
- GET `/api/accounts/{id}` — get account details
- GET `/api/accounts/{id}/transactions` — get account transactions
- POST `/api/accounts/{id}/transactions` — post transaction to account

### Transactions
- GET `/api/transactions` — query with filters (status, date range, channel)

### Reconciliation
- POST `/api/reconciliation/run` — trigger reconciliation (ADMIN only)
- GET `/api/reconciliation/reports` — list reconciliation reports

### Reports
- GET `/api/reports/export/accounts` — CSV export of accounts
- GET `/api/reports/export/transactions` — CSV export of transactions
- GET `/api/reports/export/reconciliation` — CSV export of reconciliation reports

## Security Model

### Roles
| Role | Permissions |
|------|-------------|
| ADMIN | Full access, reconciliation, exports, user management |
| ANALYST | Read all data, run exports |
| VIEWER | Read own data only |

### JWT Configuration
- Algorithm: HMAC-SHA256
- Expiration: 24 hours
- Claims: username, role

## Testing Strategy
- **Unit tests** — service layer with mocked repositories
- **Integration tests** — controller layer with MockMvc
- **Test database** — H2 in-memory with auto-schema

## Seed Data
- 1 admin user (admin / admin123)
- 5 accounts across different types
- 50 transactions spanning multiple channels and statuses
- 1 sample reconciliation report
