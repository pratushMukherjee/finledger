# FinLedger

A financial transaction ledger and reconciliation API built with Java 17 and Spring Boot. Demonstrates enterprise financial software patterns including double-entry-style transaction processing, automated balance reconciliation, JWT authentication, and Oracle-compatible SQL.

**Built as a portfolio project for a Fiserv internship application.**

---

## Tech Stack

- **Java 17** (OpenJDK)
- **Spring Boot 3.2.5** — Web, Data JPA, Security, Validation
- **H2 Database** (MODE=Oracle) — development; Oracle 19c for production
- **JWT Authentication** — HMAC-SHA256 via jjwt 0.12.5
- **springdoc-openapi** — auto-generated Swagger UI
- **OpenCSV** — financial report CSV export
- **Maven** — build tool (Maven Wrapper included)

## Quick Start

### Prerequisites
- Java 17+ (OpenJDK)

### Build & Run
```bash
cd api
./mvnw clean package
./mvnw spring-boot:run
```

The API starts on **http://localhost:8080**.

### Default Credentials
| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |

### Swagger UI
Open **http://localhost:8080/swagger-ui.html** after starting the application.

### H2 Console
Open **http://localhost:8080/h2-console** during development.
- JDBC URL: `jdbc:h2:mem:finledger;MODE=Oracle`
- Username: `sa`
- Password: *(empty)*

---

## API Reference

### Authentication
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Register new user | No |
| POST | `/api/auth/login` | Login, receive JWT | No |

**Login request:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Login response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "admin",
  "role": "ADMIN"
}
```

Use the token in subsequent requests:
```
Authorization: Bearer <token>
```

### Accounts
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/accounts` | List all accounts (paginated) | Yes |
| POST | `/api/accounts` | Create new account | ADMIN |
| GET | `/api/accounts/{id}` | Get account by ID | Yes |
| GET | `/api/accounts/{id}/transactions` | Get account's transactions | Yes |
| POST | `/api/accounts/{id}/transactions` | Post transaction to account | ADMIN, ANALYST |

**Create account:**
```json
{
  "holderName": "Jane Doe",
  "accountType": "CHECKING",
  "initialBalance": 5000.00
}
```

**Post transaction:**
```json
{
  "transactionType": "DEBIT",
  "amount": 150.00,
  "description": "Office supplies purchase",
  "category": "SUPPLIES",
  "channel": "ONLINE"
}
```

### Transactions
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/transactions` | Query transactions with filters | Yes |

**Query parameters:** `status`, `startDate`, `endDate`, `channel`, `page`, `size`

### Reconciliation
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/reconciliation/run` | Run balance reconciliation | ADMIN |
| GET | `/api/reconciliation/reports` | List reconciliation reports | ADMIN, ANALYST |

### Reports
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/reports/export/accounts` | Export accounts CSV | ADMIN, ANALYST |
| GET | `/api/reports/export/transactions` | Export transactions CSV | ADMIN, ANALYST |
| GET | `/api/reports/export/reconciliation` | Export reconciliation CSV | ADMIN, ANALYST |

---

## Architecture

```
┌────────────────────────────────────────┐
│            REST Controllers            │
│   Auth  Account  Transaction  Recon    │
├────────────────────────────────────────┤
│             Service Layer              │
│  JWT  Account  Transaction  Recon      │
│  Audit  ReportExport                   │
├────────────────────────────────────────┤
│           Repository Layer             │
│         Spring Data JPA                │
├────────────────────────────────────────┤
│        H2 (dev) / Oracle (prod)        │
└────────────────────────────────────────┘
```

### Key Design Patterns
- **Layered architecture** — controllers, services, repositories
- **DTO pattern** — Java records for request/response separation
- **Repository pattern** — Spring Data JPA with custom queries
- **Filter chain** — JWT authentication filter
- **Audit trail** — all mutations logged to audit_log table
- **Scheduled tasks** — nightly reconciliation at 2:00 AM

### Reconciliation Algorithm
1. Fetch all POSTED transactions in the reconciliation period
2. Group transactions by account
3. Calculate expected balance: sum credits minus sum debits
4. Compare calculated balance against stored account balance
5. Flag discrepancies exceeding $0.01 threshold
6. Mark matched transactions as RECONCILED
7. Generate a ReconciliationReport with statistics

### Oracle Compatibility
The schema uses Oracle-compatible SQL (VARCHAR2, NUMBER, sequences, NVL) and runs on H2 with `MODE=Oracle` for local development. Switch to the `oracle` profile for production:
```bash
./mvnw spring-boot:run -Dspring.profiles.active=oracle
```

---

## Project Structure

```
api/
├── src/main/java/com/finledger/
│   ├── FinLedgerApplication.java
│   ├── config/           # Security, OpenAPI, Scheduling
│   ├── controller/       # REST endpoints
│   ├── dto/              # Request/response records
│   ├── exception/        # Global error handling
│   ├── model/            # JPA entities
│   │   └── enums/        # Type-safe enumerations
│   ├── repository/       # Data access
│   ├── scheduler/        # Cron jobs
│   ├── security/         # JWT utilities and filter
│   └── service/          # Business logic
├── src/main/resources/
│   ├── application.yml
│   ├── application-oracle.yml
│   ├── schema.sql
│   └── data.sql
└── src/test/
    ├── java/com/finledger/
    │   ├── controller/   # MockMvc integration tests
    │   └── service/      # Unit tests
    └── resources/
        └── application.yml
```

---

## Testing

```bash
cd api
./mvnw test
```

Tests cover:
- Account creation and retrieval (MockMvc)
- Transaction posting with balance updates
- Insufficient funds handling
- Reconciliation with matching and discrepancy scenarios

---

## License

This project is a portfolio demonstration and is not licensed for production use.
