# Wallet Ledger System

A secure, full-stack digital wallet application built with Java Spring Boot and React. Supports wallet management, deposits, withdrawals, peer-to-peer transfers, transaction history, and administrative wallet controls.

Designed as a portfolio backend project with emphasis on **financial transaction integrity, security, concurrency, and maintainable architecture**.

## Features

### Authentication & Security
- User registration and login
- JWT-based authentication
- Role-based access control (USER / ADMIN)
- Secure endpoint authorization
- Centralized exception handling and structured logging

### Wallet Management
- Automatic wallet creation
- Wallet balance tracking
- Wallet lifecycle management: ACTIVE, FROZEN, CLOSED
- Administrative wallet status controls

### Financial Transactions
- Deposits and withdrawals
- Wallet-to-wallet transfers
- Insufficient balance validation
- Atomic transaction processing
- Transaction history with pagination
- Transaction status and type tracking

### Financial Integrity
- Double-entry ledger architecture
- Ledger journal and entry tracking
- Idempotency protection against duplicate requests
- Request hashing for idempotency validation
- Concurrency handling and transaction rollback support

### Frontend
- React + TypeScript dashboard
- Wallet balance overview
- Deposit, withdrawal, and transfer forms
- Transaction history with pagination
- Login and registration interface
- Responsive desktop and mobile layout

## Tech Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot |
| API | Spring Web, REST |
| Security | Spring Security, JWT |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL 16 |
| Database Migration | Flyway |
| Caching / Idempotency | Redis |
| API Documentation | Swagger / OpenAPI |
| Testing | JUnit 5, Mockito, Testcontainers |
| Frontend | React, TypeScript, Vite |
| Styling | Tailwind CSS |
| API Client | Axios |
| Build Tool | Maven, npm |
| Containerization | Docker |

## Architecture

The application follows a layered backend architecture.

```mermaid
flowchart TD
    A[React Frontend] --> B[REST API Controllers]
    B --> C[Spring Security and JWT]
    C --> D[Service Layer]
    D --> E[Repositories / JPA]
    E --> F[(PostgreSQL)]
    D --> G[Redis]
    D --> H[Ledger and Transaction Processing]
    H --> F
```

### Backend Layers

- **Controller Layer:** Handles HTTP requests, validation, and API responses.
- **Service Layer:** Implements business logic and transaction workflows.
- **Repository Layer:** Handles persistence through Spring Data JPA.
- **Security Layer:** Validates JWTs and enforces authorization.
- **Ledger Layer:** Records financial movements using journal entries.
- **Idempotency Layer:** Prevents duplicate processing of retried requests.

## Transaction Integrity

Financial operations are designed to preserve wallet consistency.

- Database transactions protect multi-step financial operations.
- Balance validation prevents withdrawals beyond available funds.
- Transfers coordinate sender debit and receiver credit.
- Idempotency records help prevent duplicate processing when requests are retried.
- Ledger entries provide a structured record of financial movements.

## API Overview

| Module | Functionality |
|---|---|
| Authentication | Register and login |
| Wallet | View wallet and balance |
| Transactions | Deposit, withdraw, transfer |
| History | Retrieve paginated transaction records |
| Administration | Manage wallet status |
| API Documentation | Swagger UI |

Swagger UI is available locally at:

`http://localhost:8080/swagger-ui/index.html`

## Local Setup

### Prerequisites

- Java 21
- Maven
- Node.js and npm
- Docker
- PostgreSQL 16
- Redis 7

### 1. Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd wallet-ledger
```

### 2. Start PostgreSQL and Redis

Start your PostgreSQL and Redis instances using Docker or an existing local installation.

Ensure PostgreSQL is configured with the required database and credentials.

### 3. Configure environment variables

Configure the following variables in your local environment or IntelliJ run configuration:

```env
DB_URL=jdbc:postgresql://localhost:5432/wallet_ledger
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_jwt_secret
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=
```

**Never commit actual credentials, JWT secrets, or environment files to Git.**

### 4. Run the backend

From the project root:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend URL:

`http://localhost:8080`

### 5. Run the frontend

Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

`http://localhost:5173`

## Testing

Run the backend test suite:

```powershell
.\mvnw.cmd clean test
```

Build the frontend for production:

```bash
cd frontend
npm run build
```

The project includes unit and integration tests covering service logic, idempotency, transaction concurrency, rollback behavior, and administrative functionality.

## Project Goals

This project demonstrates practical backend engineering concepts relevant to financial applications:

- REST API design
- Authentication and authorization
- Database transactions
- Concurrency control
- Idempotent request processing
- Ledger-based accounting
- Integration testing
- Full-stack application development

## Future Improvements

- Cloud deployment
- CI/CD pipeline
- Monitoring and observability
- Enhanced audit and reporting features
- Production-grade infrastructure and secret management

---

**Wallet Ledger System** — A portfolio project focused on secure financial workflows and reliable backend engineering.
