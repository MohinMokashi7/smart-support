# Smart Support

Smart Support is a backend project for managing support tickets. It will help support teams track requests from submission to resolution and use AI to assist with triage.

## Current development status

Phase 1.3 adds JPA mappings and Spring Data repositories for users, tickets, messages and status history. Ticket queries support pagination. Message and history queries return records in chronological order.

Business workflows, HTTP endpoints, authentication and AI features are planned. The history entity provides storage for status changes. Automatic recording of transitions is planned for the service layer.

## Project objectives

- Give support teams a consistent way to create, assign and track tickets.
- Help agents prioritize requests and draft replies with AI assistance.
- Keep the backend in a single deployable modular monolith organized by layer.

## Architecture

Under `com.smartsupport`, the `entity` package holds JPA mappings, `enums` defines roles, statuses and priorities, and `repository` contains Spring Data interfaces.

Future layers will use `dto.request`, `dto.response`, `service`, `controller`, `exception`, `config`, `security`, `ai` and `kafka`. Create packages as their implementations are added.

## Current technology stack

| Area | Technology |
| --- | --- |
| Language and framework | Java 21 and Spring Boot 3.5.16 |
| Web dependencies | Spring Web and Validation |
| Persistence dependencies | Spring Data JPA and MySQL Connector/J |
| Build and tooling | Maven 3.9.16 via Maven Wrapper, Lombok, JAR packaging |

## Planned technologies

- Spring AI with the Gemini free-tier API for AI assistance
- Spring Security for access control
- JUnit 5 and Mockito for testing
- Apache Kafka for event processing
- Swagger/OpenAPI for API documentation
- Docker for containerization

## Prerequisites

Install JDK 21 and make it available through JAVA_HOME or PATH. The first build needs internet access to download Maven and dependencies. Compilation requires neither a separate Maven installation nor a running MySQL server.

## Runtime configuration

Use `src/main/resources/application.properties` exclusively. For startup, make the MySQL database `smart_support` available and supply `DB_PASSWORD` through the process environment. Keep credentials out of version control. Hibernate is configured to update the schema on startup.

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
