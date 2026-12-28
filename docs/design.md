# Async Code Judge: Design Document

## 1. Overview

A backend service for judging code submissions. A client submits for a problem
and immediately receives a submission id with status `QUEUED`. Judging will
happen in the background, and the client polls `GET /api/submissions/{id}`.

This describes the Week 2 state. The judging worker is not built yet, and a
submission does not yet store source code.

## 2. Goals and non-goals

**Goals**

- Respond to a submission immediately, without waiting for judging
- Persist users, problems, test cases and submissions in PostgreSQL
- Expose a REST API with correct status codes and consistent errors

**Non-goals (for now)**

- Authentication and authorization
- Executing code
- Horizontal scaling of workers
- Pagination

## 3. Architecture

| Layer | Package | Responsibility |
|---|---|---|
| Controller | `controller` | Routes, request parsing, status codes, response DTOs |
| Service | `service` | Business rules and transactions |
| Repository | `repository` | Database access through Spring Data JPA |
| Entity | `entity` | Classes mapped to tables |

A request flows `Client -> Controller -> Service -> Repository -> PostgreSQL`.
Dependencies are injected through constructors. All errors are handled by one
`GlobalExceptionHandler`.

## 4. Data model

```mermaid
erDiagram
    USERS ||--o{ SUBMISSIONS : makes
    PROBLEMS ||--o{ SUBMISSIONS : receives
    PROBLEMS ||--o{ TEST_CASES : has
```

| Table | Columns | Rules |
|---|---|---|
| `users` | id, username, email, created_at | username and email unique |
| `problems` | id, title, slug, description, difficulty, time_limit_ms, memory_limit_mb, created_at | slug unique, limits above 0 |
| `test_cases` | id, problem_id, input, expected_output, is_sample | deleted with its problem; index on problem_id |
| `submissions` | id, language, status, user_id, problem_id | user and problem cannot be deleted while referenced |

**Status lifecycle**

```mermaid
stateDiagram-v2
    [*] --> QUEUED
    QUEUED --> RUNNING
    RUNNING --> ACCEPTED
    RUNNING --> REJECTED
    ACCEPTED --> [*]
    REJECTED --> [*]
```

Only `QUEUED` is used today.

## 5. API

The endpoint list is in the [README](../README.md#api).

Errors use `{ "status", "error", "message" }`:

- **400:** invalid input, bad JSON, wrong enum value, unsupported language
- **404:** record not found
- **409:** unique or foreign key violation
- **500:** anything unexpected (logged, details hidden from the client)

## 6. Key decisions

**Decision 1: Store enums as strings.**
Alternative: ordinals (0, 1, 2).
Reason: reordering an enum would silently change the meaning of existing rows.

**Decision 2: DTOs for requests and responses.**
Alternative: expose entities.
Reason: clients cannot set `id` or `status`, and database relationships do not leak into the JSON.

**Decision 3: Centralized error handling.**
Alternative: try/catch in every controller.
Reason: one error shape and short controllers.

**Decision 4: Supported languages come from configuration.**
Alternative: a hardcoded list.
Reason: adding a language is a config change.

**Decision 5: Flyway migrations with `ddl-auto=validate`.**
Alternative: let Hibernate change the schema with `ddl-auto=update`.
Reason: schema changes are versioned and repeatable, and startup fails if entities and tables disagree.

**Decision 6: Lowercase the language in `SubmissionService`.**
Alternative: compare ignoring case everywhere.
Reason: `Java` and `java` are stored the same way, so queries stay simple.

**Decision 7: No update endpoint for submissions.**
Alternative: `PUT /api/submissions/{id}`.
Reason: a submission is a record of what the user sent. Only the judge should change its status.

**Decision 8: Return 409 from database constraint violations.**
Alternative: check in Java before saving.
Reason: two simultaneous requests can both pass a check, but the database constraint cannot be raced.

**Decision 9: Show only sample test cases.**
Alternative: list every test case.
Reason: hidden cases would let users hardcode answers.

## 7. Future work

- Integration tests against a real PostgreSQL container
- Background worker that moves submissions through the status lifecycle
- Store source code, output and timestamps on submissions
- Pagination for list endpoints
- Authentication