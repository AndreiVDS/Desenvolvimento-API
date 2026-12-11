# Tarefas API

[![CI](https://github.com/AndreiVDS/Desenvolvimento-API/actions/workflows/ci.yml/badge.svg)](https://github.com/AndreiVDS/Desenvolvimento-API/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)
![Spring Boot 3.5](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![tests](https://img.shields.io/badge/tests-12_passing-6e9f18)
![license](https://img.shields.io/badge/license-MIT-blue)

A small **REST API for managing tasks**, built with Spring Boot. Structured the way a real
service is: request/response DTOs, bean validation, a service layer, proper HTTP semantics,
a global error handler, versioned database migrations, health checks, tests at each layer —
including an end-to-end test against a **real MySQL** started by Testcontainers — OpenAPI docs and a
one-command Docker setup.

## Endpoints

Base path: `/tarefas`

| Method | Path | Success | Notes |
|---|---|---|---|
| `POST` | `/tarefas` | `201 Created` + `Location` | body validated; `400` with per-field errors if invalid |
| `GET` | `/tarefas` | `200` | paginated; filters `?responsavel=` (partial, case-insensitive) and `?concluida=true\|false`; `?page=0&size=20&sort=dataEntrega,asc` |
| `GET` | `/tarefas/{id}` | `200` | `404` (RFC 7807 `ProblemDetail`) if missing |
| `PUT` | `/tarefas/{id}` | `200` | validated; `404` if missing; `409` if the task is already done |
| `PATCH` | `/tarefas/{id}/concluir` | `200` | marks the task as done |
| `DELETE` | `/tarefas/{id}` | `204 No Content` | `404` if missing |

**Request** — `{ nome, dataEntrega (yyyy-MM-dd, today or later), responsavel }`, all required.
**Response** — `{ id, nome, dataEntrega, responsavel, concluida, criadaEm }` (the JPA entity is never exposed).
The list returns `{ conteudo: [...], pagina, tamanho, totalItens, totalPaginas }`.

Health: **`/actuator/health`** (also used by the Docker `HEALTHCHECK`).

Interactive docs: **`/swagger-ui.html`** · OpenAPI JSON: `/v3/api-docs`.

## Architecture

```
Controller  → HTTP only: status codes, Location header, @Valid
  Service   → business rules, not-found handling
  Repository → Spring Data JPA
DTOs        → TarefaRequest (validated) / TarefaResponse
Advice      → GlobalExceptionHandler → ProblemDetail for 404, 400 and 409
Flyway      → db/migration/V1__cria_tabela_tarefas.sql (Hibernate only validates the schema)
```

Business rules live in the entity (`Tarefa.atualizar` refuses to edit a finished task), the service
is `@Transactional`, and listing is a single paginated JPQL query with optional filters.

## Stack

`Java 17` · `Spring Boot 3.5` · `Spring Web` · `Spring Data JPA` · `Bean Validation` · `Flyway` ·
`Spring Boot Actuator` · `springdoc-openapi` · `MySQL` (runtime) / `H2` (fast tests) · `Testcontainers` ·
`Maven` · `JUnit 5` + `Mockito` · `Docker` (non-root image with healthcheck)

## Run

### Docker (app + MySQL)

```bash
docker compose up --build      # API on http://localhost:8080, Swagger at /swagger-ui.html
```

### Locally

Needs a MySQL database `tarefas_db` — Flyway creates and migrates the tables on startup.
Credentials come from env vars, with a local default:

```bash
export SPRING_DATASOURCE_PASSWORD=yourpassword
./mvnw spring-boot:run
./mvnw test                    # 12 tests: @WebMvcTest, @DataJpaTest, context, and a full flow on real MySQL
                               # (Testcontainers; skipped automatically if Docker is not available)
```

## Example

```bash
curl -i -X POST http://localhost:8080/tarefas \
  -H "Content-Type: application/json" \
  -d '{"nome":"Entregar relatório","dataEntrega":"2026-12-30","responsavel":"Andrei"}'
# → 201 Created, Location: /tarefas/1

curl -s http://localhost:8080/tarefas/999
# → 404 { "type":"about:blank","title":"Not Found","status":404,"detail":"Tarefa 999 não encontrada" }

curl -s -X POST http://localhost:8080/tarefas -H "Content-Type: application/json" -d '{}'
# → 400 { ..., "detail":"Um ou mais campos são inválidos", "errors":{ "nome":"nome é obrigatório", ... } }
```

## Tests

| Test | Scope |
|---|---|
| `TarefaControllerTest` | `@WebMvcTest` + mocked service — status codes, `Location`, validation `400`, `404` |
| `TarefaRepositoryTest` | `@DataJpaTest` on H2 — persistence round-trip, `existsById` after delete |
| `TarefasApiApplicationTests` | context loads (H2) |
