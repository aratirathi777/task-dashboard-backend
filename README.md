# Task Dashboard Backend

> **Portfolio project** — built by Arati Rathi to demonstrate a secured CRUD backend.
> Demo data only; not client work.

## What / Why / How
- **What:** Register/login, then create, list (paginated), update and delete your own tasks.
- **Why:** Almost every product needs auth + owner-scoped CRUD + pagination. This shows all three cleanly.
- **How:** Spring Boot 4 + JPA. Login returns a signed token (JWT-style: payload + HMAC-SHA256
  signature, 1-hour expiry). A servlet filter protects `/api/tasks/**`; every query is scoped to
  the token owner, so one user can never see another user's tasks.

## Run it
```bash
mvn test
mvn spring-boot:run        # H2 in-memory, http://localhost:8080
# or with PostgreSQL:
docker compose up --build
```
Needs Java 21 (or Docker).

## API
| Method | Path | Purpose |
|---|---|---|
| POST | /api/auth/register | Create account |
| POST | /api/auth/login | Get Bearer token |
| POST | /api/tasks | Create task (token required) |
| GET | /api/tasks?page=0&size=10 | List my tasks, paginated |
| PUT | /api/tasks/{id} | Update my task |
| DELETE | /api/tasks/{id} | Delete my task |

## Architecture
Auth filter (token check) → Controllers → JPA repositories (owner-scoped queries) → H2 locally /
PostgreSQL via Docker Compose. Secrets come from environment variables (`AUTH_SECRET`, `DB_*`).

Honest note: password hashing here is demo-grade SHA-256. Production should use BCrypt and a
proper JWT library — saying this clearly in an interview is a strength, not a weakness.

## Interview me kaise explain karein (Arati ke liye)
- "Token me email aur expiry hai, HMAC signature se tampering pakda jata hai. Filter har
  /api/tasks request par token verify karta hai."
- "Har query ownerEmail se scoped hai, isliye dusre user ka task id guess karke bhi access nahi hota —
  404 milta hai."
- "List API paginated hai aur page size cap kiya hai taaki koi ek request me poora table na kheench le."

## Contributors
- **Arati Rathi** ([@aratirathi777](https://github.com/aratirathi777)) — design, implementation and tests. Portfolio project, built to demonstrate production patterns from insurance and payments work.
