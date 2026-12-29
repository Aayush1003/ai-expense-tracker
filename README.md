# HomeLedger AI — Household Expense & Budget Tracker

A **Java 21 + Spring Boot 3.4 Microservices + React 18 TypeScript** application for managing household expenditures, recurring bills, fair-share member splits, monthly category budgets, savings goals, and local AI-powered expense parsing & insights.

## System Architecture

```mermaid
flowchart LR
    UI["React 18 + Vite (5173)"] --> GW["API Gateway (8080)"]
    GW --> EU["Eureka Discovery (8761)"]
    GW --> US["user-service (8081)"]
    GW --> ES["expense-service (8082)"]
    GW --> BS["budget-service (8083)"]
    GW --> AI["ai-insight-service (8084)"]
    ES -- "OpenFeign + Resilience4j" --> AI
    US --> DB1[("PostgreSQL: expense_user_db")]
    ES --> DB2[("PostgreSQL: expense_core_db")]
    BS --> DB3[("PostgreSQL: expense_budget_db")]
```

## Microservices Overview

| Service | Port | Database | Responsibility |
| --- | --- | --- | --- |
| `discovery-service` | `8761` | — | Netflix Eureka Service Registry |
| `api-gateway` | `8080` | — | Single entry point, CORS, `X-Correlation-Id` tracing, routing |
| `user-service` | `8081` | `expense_user_db` | Households, invite codes, members, BCrypt + JWT auth |
| `expense-service` | `8082` | `expense_core_db` | Household expenses, recurring bills, member splits, Feign + CircuitBreaker |
| `budget-service` | `8083` | `expense_budget_db` | Category monthly caps & household savings goals |
| `ai-insight-service` | `8084` | — | Local NLP expense parser, auto-categorizer, spend forecast & alerts |
| `frontend` | `5173` | — | React + TypeScript UI with built-in Architecture & Flow explorer |

## Quick Start

### 1. Create PostgreSQL Databases
Ensure PostgreSQL is running on `localhost:5432` (or start via `docker compose up -d postgres`), then execute [`infra/init-databases.sql`](infra/init-databases.sql):
- `expense_user_db`
- `expense_core_db`
- `expense_budget_db`

### 2. Build All Java Microservices
```bash
mvn clean compile
```

### 3. Start Services (in separate terminals, Eureka first)
```bash
mvn -pl discovery-service spring-boot:run
mvn -pl api-gateway spring-boot:run
mvn -pl ai-insight-service spring-boot:run
mvn -pl user-service spring-boot:run
mvn -pl expense-service spring-boot:run
mvn -pl budget-service spring-boot:run
```

### 4. Start React Frontend
```bash
cd frontend
npm install
npm run build
npm run dev
```
Open `http://localhost:5173`. Sample household data (`Home Sweet Home`, members `Aayush Sharma` and `Priya Sharma`) is automatically seeded on first boot.

## Learning Path
Read [`docs/BEGINNER_TO_EXPERT_GUIDE.md`](docs/BEGINNER_TO_EXPERT_GUIDE.md) for a step-by-step walkthrough from Beginner → Intermediate → Flow Architect level.
