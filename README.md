# Async Code Judge

A Spring Boot backend for managing coding problems and code submissions. A client
posts a submission, gets an id back immediately with status `QUEUED`, and polls
for the result. The judging worker is not built yet.

Design and decisions: [docs/design.md](docs/design.md)

## Tech stack

- Java 25, Spring Boot 4.1.1 (Web, Data JPA, Validation), Maven
- PostgreSQL 17 (Docker Compose)
- Flyway migrations

## Run locally

You need JDK 25, Git and Docker Desktop (running).

```bash
git clone https://github.com/MohitAgarwal17/async-code-judge.git
cd async-code-judge
cp .env.example .env    # then set a password in .env
docker compose up -d
./mvnw spring-boot:run
```

On Windows PowerShell, use `.\mvnw.cmd spring-boot:run`.

Flyway creates the schema on startup. The API runs at `http://localhost:8080`.

Stop the database with `docker compose down`. Adding `-v` also **deletes all its data**.

## API

| Method | Path | Description | Success |
|---|---|---|---|
| POST | `/api/users` | Create a user | 201 |
| GET | `/api/users` | List users | 200 |
| GET | `/api/users/{id}` | Get a user | 200 |
| PUT | `/api/users/{id}` | Replace a user | 200 |
| DELETE | `/api/users/{id}` | Delete a user | 204 |
| POST | `/api/problems` | Create a problem | 201 |
| GET | `/api/problems` | List problems | 200 |
| GET | `/api/problems/{id}` | Get a problem | 200 |
| PUT | `/api/problems/{id}` | Replace a problem | 200 |
| DELETE | `/api/problems/{id}` | Delete a problem and its test cases | 204 |
| POST | `/api/problems/{problemId}/test-cases` | Add a test case | 201 |
| GET | `/api/problems/{problemId}/test-cases` | List sample test cases only | 200 |
| PUT | `/api/problems/{problemId}/test-cases/{id}` | Replace a test case | 200 |
| DELETE | `/api/problems/{problemId}/test-cases/{id}` | Delete a test case | 204 |
| POST | `/api/submissions` | Create a submission | 201 |
| GET | `/api/submissions` | List submissions (optional `?status=QUEUED`) | 200 |
| GET | `/api/submissions/{id}` | Get a submission | 200 |
| DELETE | `/api/submissions/{id}` | Delete a submission | 204 |

## Example

Sample request bodies are in `test-data/`. On a fresh database:

```bash
curl -i -X POST http://localhost:8080/api/users -H "Content-Type: application/json" -d "@test-data/user.json"
curl -i -X POST http://localhost:8080/api/problems -H "Content-Type: application/json" -d "@test-data/problem.json"
curl -i -X POST http://localhost:8080/api/submissions -H "Content-Type: application/json" -d "@test-data/submission-day7.json"
```

On Windows PowerShell, use `curl.exe` instead of `curl`.

The submission request and response:

```json
{ "userId": 1, "problemId": 1, "language": "java", "sourceCode": "public class Main {}" }
```

```json
{ "id": 1, "language": "java", "status": "QUEUED", "userId": 1, "problemId": 1 }
```

## Errors

Every error has the same shape:

```json
{ "status": 409, "error": "Conflict", "message": "Slug has already been taken" }
```

| Status | When |
|---|---|
| 400 | Invalid input, bad JSON, unsupported language |
| 404 | Record not found |
| 409 | Duplicate slug, username or email, or deleting a record that is still in use |
| 500 | Unexpected server error |

## Configuration

Supported languages are set in `application.properties`:

```properties
judge.supported-languages=java,c++,python,javascript
```

## Project structure

```
src/main/java/com/mohit/asyn_code_judge/
├── controller/   HTTP endpoints
├── service/      business rules
├── repository/   database access (Spring Data JPA)
├── entity/       database-mapped classes
├── dto/          request and response shapes
└── exception/    custom exceptions and the global handler
src/main/resources/db/migration/   Flyway SQL files
```

## Status

Week 2 complete: entities with migrations, CRUD endpoints, validation and clear
error responses. Next: integration tests, then the background judging worker.