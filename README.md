# Smart Support

Smart Support is a backend project for managing support tickets. It will help support teams track requests from submission to resolution and use AI to assist with triage.

## Current development status

Phase 1 is complete. The project has a Spring Boot entry point, YAML application name, Maven build and cross-platform wrapper. Compilation has been verified with Java 21. Application startup has not been verified.

Ticket endpoints, database configuration, authentication and AI features are planned. No ticket workflows are implemented yet.

## Project objectives

- Give support teams a consistent way to create, assign and track tickets.
- Help agents prioritize requests and draft replies with AI assistance.
- Keep the backend in a single deployable modular monolith organized by business capability.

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
