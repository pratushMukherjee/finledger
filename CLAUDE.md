# FinLedger — AI Assistant Context

## What is this project?
FinLedger is a financial transaction ledger and reconciliation API built with Java 17 and Spring Boot 3.2.5. It is a portfolio project demonstrating enterprise financial software patterns for a Fiserv internship application.

## Tech Stack
- **Language:** Java 17 (OpenJDK)
- **Framework:** Spring Boot 3.2.5
- **Database:** H2 in-memory (MODE=Oracle) for development; Oracle 19c for production
- **Auth:** JWT (HMAC-SHA256) via jjwt 0.12.5
- **API Docs:** springdoc-openapi (Swagger UI)
- **CSV Export:** OpenCSV 5.9
- **Build:** Maven (use `./mvnw` wrapper)

## Project Structure
```
2/finledger/
  api/                        # Spring Boot Maven project
    src/main/java/com/finledger/
      config/                 # Security, OpenAPI, Scheduling config
      model/                  # JPA entities
        enums/                # AccountType, TransactionStatus, etc.
      repository/             # Spring Data JPA repos
      dto/                    # Request/response DTOs (Java records)
      security/               # JWT filter and util
      exception/              # Global exception handler
      service/                # Business logic
      controller/             # REST controllers
      scheduler/              # Scheduled tasks (daily reconciliation)
    src/main/resources/
      application.yml         # H2 (MODE=Oracle) config
      application-oracle.yml  # Oracle production profile
      schema.sql              # Oracle-compatible DDL
      data.sql                # Seed data
    src/test/                 # Unit and integration tests
```

## Key Commands
```bash
cd api
./mvnw clean package           # Build and test
./mvnw spring-boot:run         # Run on port 8080
./mvnw test                    # Run tests only
```

## API Endpoints
- `POST /api/auth/login` — get JWT token (default: admin/admin123)
- `POST /api/auth/register` — create new user
- `GET/POST /api/accounts` — account CRUD
- `GET/POST /api/accounts/{id}/transactions` — transaction management
- `GET /api/transactions` — filtered transaction queries
- `POST /api/reconciliation/run` — run reconciliation (ADMIN only)
- `GET /api/reconciliation/reports` — view reports
- `GET /api/reports/export/{type}` — CSV export (ADMIN/ANALYST)

## Database
H2 console available at `/h2-console` during development.
- JDBC URL: `jdbc:h2:mem:finledger;MODE=Oracle`
- Username: `sa` / Password: (empty)

## Design Decisions
- DTOs are Java records for immutability
- Oracle-compatible SQL (VARCHAR2, NUMBER, sequences, NVL)
- Account numbers formatted as FIN-XXXXX-XXXX
- Transaction references formatted as TXN-YYYYMMDD-XXXXXX
- Reconciliation compares calculated vs stored balances
- Audit log tracks all mutations
- Nightly scheduled reconciliation at 2:00 AM
