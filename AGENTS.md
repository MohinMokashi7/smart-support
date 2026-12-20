# Smart Support

Build a portfolio-oriented backend for managing support tickets with AI assistance.

## Technology stack

- Java 21, Spring Boot 3.5.16, Maven Wrapper and JAR packaging.
- Spring Web, Spring Data JPA, MySQL, Validation and Lombok.
- Planned: Spring Security with JWT, Spring AI with Gemini free tier, JUnit 5, Mockito, Kafka, Swagger/OpenAPI and Docker.

## Architecture

- Maintain a single layered monolith rooted at `com.smartsupport`.
- Organize packages by layer, not by feature.
- Use `entity`, `enums`, `repository`, `dto.request`, `dto.response`, `service`, `controller`, `exception` and `config`.
- Introduce `security`, `ai` and `kafka` when required.
- Do not create empty packages or unnecessary abstractions.
- Do not introduce microservices, Redis, RAG, vector databases, complex AI agents, Kubernetes or frontend components.

## Coding standards

- Keep code simple, readable and maintainable.
- Use constructor injection for Spring components.
- Use DTOs for REST requests and responses.
- Never expose passwords or JPA entities directly through REST APIs.
- Use appropriate validation, exception handling and transaction boundaries.
- Store JPA enums as strings.
- Prefer lazy-loading relationships and avoid unnecessary cascading.
- Avoid Lombok `@Data` on JPA entities.

## Configuration and security

- Use `application.properties` exclusively.
- Keep credentials and API keys in external configuration.
- Never hardcode, expose or commit secrets.
- Do not modify database credentials or global environment settings without approval.
- Never persist plaintext user passwords.

## Development workflow

- Read `PROJECT_STATUS.md` before starting a new implementation task.
- Implement only the explicitly approved task.
- Do not introduce future-phase technologies prematurely.
- Preserve existing functionality and architectural decisions.
- Avoid unrelated refactoring and unnecessary dependencies.
- Update `PROJECT_STATUS.md` after implementation with actual changes, verification results and pending work.
- Do not mark unverified functionality as verified.
- Keep documentation concise and avoid duplicating information across files.

## Learning methodology

- Implement routine CRUD boilerplate efficiently.
- Spring Security, Spring AI, JUnit, Mockito and Kafka are dedicated learning phases.
- During learning phases, implement only explicitly requested concepts and components.
- Do not automatically complete an entire learning phase.

## Verification and Git

- Work from the repository root.
- Verify compilation using `.\mvnw.cmd clean compile` on Windows or `./mvnw clean compile` on Linux.
- Report runtime verification only when actually performed.
- Do not request or expose credentials to perform runtime verification.
- Do not commit or push unless explicitly instructed.
- Report modified files, verification results, assumptions and blockers concisely.