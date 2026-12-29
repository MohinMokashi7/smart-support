# Smart Support

Smart Support is a backend project for managing support tickets. It will help support teams track requests from submission to resolution and use AI to assist with triage.

## Current development status

**Phase 2 — Spring Security and JWT is complete.** Phase 3A is the next development phase.

The REST API manages users, tickets, messages and status history. Customers can register and log in. Protected endpoints require a signed bearer JWT on each request and check the caller's current account and role.

## Project objectives

- Give support teams a consistent way to create, assign and track tickets.
- Help agents prioritize requests and draft replies with AI assistance.
- Keep the backend in a single deployable modular monolith organized by layer.

## Architecture

Under `com.smartsupport`, the `entity` package holds JPA mappings, `enums` defines roles, statuses and priorities, and `repository` contains Spring Data interfaces.

Controllers use request and response DTOs. Services implement business logic. The `config` and `security` packages handle authentication and token issuance.

## Current technology stack

| Area | Technology |
| --- | --- |
| Language and framework | Java 21 and Spring Boot 3.5.16 |
| Web dependencies | Spring Web and Validation |
| Security | Spring Security, BCrypt and Nimbus JWT |
| Persistence dependencies | Spring Data JPA and MySQL Connector/J |
| Build and tooling | Maven 3.9.16 via Maven Wrapper, Lombok, JAR packaging |

## Planned technologies

- Spring AI with the Gemini free-tier API for AI assistance
- JUnit 5 and Mockito for testing
- Apache Kafka for event processing
- Swagger/OpenAPI for API documentation
- Docker for containerization

## Prerequisites

Install JDK 21 and make it available through JAVA_HOME or PATH. The first build needs internet access to download Maven and dependencies. Compilation requires neither a separate Maven installation nor a running MySQL server.

## Runtime configuration

Use `src/main/resources/application.properties` exclusively. For startup, make the MySQL database `smart_support` available and supply `DB_PASSWORD` through the process environment. Keep credentials out of version control. Hibernate is configured to update the schema on startup.

Startup also requires `JWT_SECRET`, a standard Base64 encoding of at least 32 cryptographically random bytes. For a temporary local key in Windows PowerShell, run the following in the same shell used to launch the application.

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
[Array]::Clear($bytes, 0, $bytes.Length)
.\mvnw.cmd spring-boot:run
```

For IDE launches, provide the variable privately in the application process environment. Keep the key out of shared run configurations and source control. Generating a new key invalidates previously signed tokens.

## Authentication

Send JSON with `Content-Type: application/json` and no Authorization header to these public endpoints.

- `POST /api/auth/register` accepts `name`, `email` and `password`. It creates a customer and returns HTTP 201. Use a new email for development accounts with legacy password data. Registration allows 6–72 characters locally and enforces the BCrypt limit of 72 UTF-8 bytes.
- `POST /api/auth/login` accepts `email` and `password`. It returns HTTP 200 with `accessToken`, `tokenType` and `expiresIn` (900 seconds by default). Keep tokens private. Use HTTPS outside localhost.

Send `Authorization: Bearer <accessToken>` on protected requests. Use `GET /api/auth/me` to retrieve the signed-in user's profile. The API uses no authentication cookies or HTTP Basic.

## Ticket access

| Operation | Customer | Agent | Admin |
| --- | --- | --- | --- |
| List or read tickets, read history, read or send messages | Own | Assigned | All |
| Create tickets | Own, default MEDIUM priority | No | No |
| Edit title or description | Own | No | All |
| Assign or reassign to an agent | No | No | All |
| Update priority | No | Assigned | All |
| Change status | Close or reopen own resolved tickets | Start, resolve or reopen assigned tickets | All valid transitions |
| List users or look up a user by ID | No | No | Yes |

Closed tickets are read-only. Send no `X-User-Id` header. The server derives creators, message senders and history actors from the authenticated account. Assignment still accepts `assignedToId` as the target agent.

`GET /api/tickets` accepts one optional filter from `creatorId`, `assignedAgentId`, `status` and `priority`. Filters narrow the caller's visible tickets before pagination and counting. Existing Postman requests that assume unrestricted access need role-specific bearer tokens.

## Postman integration tests

The manual Postman Collection Runner run against the local MySQL-backed application passed all 734 assertions across 169 requests, with 0 failures, 0 errors and 0 skipped assertions. The run took 21.976 seconds and averaged 37 ms per response.

Import [Smart Support - Security and CRUD API](postman/Smart-Support-Security-and-CRUD.postman_collection.json) and follow the [isolated database, account and Collection Runner instructions](postman/SECURITY.md). The 12 folders cover all 15 REST operations in 169 requests and 734 tests. Use the security collection for current API testing. The original Phase 1 collection is preserved for reference.

## Build with Maven

Run the appropriate command from the repository root.

### Windows PowerShell

```powershell
.\mvnw.cmd clean compile
```

### Linux or macOS

```sh
./mvnw clean compile
```

A successful compile prints `BUILD SUCCESS` and writes classes to `target/classes/`. To build the JAR, replace `clean compile` with `clean package`. Maven writes the artifact to `target/smart-support-0.0.1-SNAPSHOT.jar`.
