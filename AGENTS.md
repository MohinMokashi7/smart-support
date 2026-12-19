# Smart Support

Build a backend for managing support tickets with future AI assistance.

## Stack
Use Java 21, Spring Boot 3.5.16, Maven Wrapper and JAR packaging.
The backend uses Spring Web, Spring Data JPA, MySQL Connector/J, Validation and Lombok.

## Development rules
- Keep one backend modular monolith rooted at com.smartsupport. Organize future modules by business capability. Avoid microservices and unnecessary abstractions.
- Phase 1 covers initialization only. Defer entities, repositories, services and controllers.
- Defer Spring AI with Gemini free tier, JUnit 5, Mockito, Kafka, Swagger/OpenAPI, Docker and Spring Security until requested.
- Use application.yml and external configuration for secrets. Never hardcode or commit credentials or API keys.
- Work from the repository root. Keep global environment settings unchanged. Do not push to a remote.
- Verify compilation with .\mvnw.cmd clean compile on Windows or ./mvnw clean compile on Linux.
- Report startup only after verifying it separately.
