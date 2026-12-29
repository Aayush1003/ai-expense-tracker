# Beginner-to-Architect Guide

This guide explains how **HomeLedger AI** is structured so anyone—from a Java/React beginner to a distributed-systems architect—can trace every request end-to-end.

---

## Level 1: Beginner — How Data Flows in One Click
When you type `"Paid 1450 for groceries and milk at DMart via UPI"` in the React UI:
1. **React (`frontend/src/api.ts`)** sends `POST /api/ai/parse`.
2. **Vite Dev Proxy** forwards `/api/*` to **API Gateway (`localhost:8080`)**.
3. **API Gateway** matches `/api/ai/**` and asks **Eureka (`8761`)** where `ai-insight-service` lives.
4. **AI Insight Service (`8084`)** runs `NaturalLanguageExpenseParser` + `LocalRuleBasedCategorizer` and returns JSON with `amount: 1450`, `category: GROCERIES`, `merchant: DMart`, `paymentMethod: UPI`, and `confidence: 0.92`.
5. When you click **Save Household Expense**, React sends `POST /api/expenses` → **Expense Service (`8082`)** → saves to `expense_core_db` in PostgreSQL.

---

## Level 2: Intermediate — Clean Spring Boot Patterns Used
- **DTOs with Java 21 `record`s**: Immutable request/response contracts (`AuthDtos`, `ExpenseDtos`, `AiDtos`) keep JPA entities decoupled from REST payloads.
- **Database-per-Service**: `user-service`, `expense-service`, and `budget-service` each own a dedicated PostgreSQL database (`expense_user_db`, `expense_core_db`, `expense_budget_db`)—no cross-database foreign keys or shared tables.
- **Automatic Seeding (`DataSeeder`)**: On first startup, `CommandLineRunner` seeds a realistic household, members, expenses, recurring bills, budgets, and savings goals if tables are empty.

---

## Level 3: Expert / Flow Architect — Resilience & Extensibility
1. **Observability at the Edge (`CorrelationLoggingFilter`)**:
   Every request entering `api-gateway` gets an `X-Correlation-Id` header and latency log (`[a1b2c3d4] POST /api/expenses -> 201 CREATED (18 ms)`).
2. **Fault-Tolerant Inter-Service Calls (OpenFeign + Resilience4j)**:
   If you create an expense *without* specifying a category, `expense-service` calls `ai-insight-service` via `AiInsightClient` wrapped in `@CircuitBreaker(name = "aiCategorizer", fallbackMethod = "categorizeFallback")`. If `ai-insight-service` is offline or slow, the circuit breaker trips and falls back to `OTHER` so household expense logging **never fails**.
3. **Strategy Pattern for Pluggable AI (`AiCategorizerStrategy`)**:
   `ai-insight-service` programs against an interface, not a concrete AI vendor. `LocalRuleBasedCategorizer` runs 100% offline with zero API keys; you can add a Gemini or OpenAI implementation later by adding one `@Service` bean without touching controllers or `expense-service`.

---

## End-to-End Sequence Diagram

```mermaid
sequenceDiagram
    actor User
    participant React as React UI (5173)
    participant GW as API Gateway (8080)
    participant ES as Expense Service (8082)
    participant AI as AI Insight Service (8084)
    participant DB as PostgreSQL

    User->>React: Submit expense without category
    React->>GW: POST /api/expenses
    GW->>ES: Forward with X-Correlation-Id
    ES->>AI: Feign POST /api/ai/categorize (CircuitBreaker)
    alt AI Service Healthy
        AI-->>ES: {category: GROCERIES, confidence: 0.92}
    else AI Service Down
        ES-->>ES: Fallback -> {category: OTHER, confidence: 0.0}
    end
    ES->>DB: INSERT INTO expenses
    DB-->>ES: Saved Entity
    ES-->>GW: 201 Created
    GW-->>React: JSON Response
```
