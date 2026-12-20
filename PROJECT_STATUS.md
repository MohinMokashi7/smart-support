# Smart Support — Project Status

Last updated: 2026-12-20

## Current phase

Phase 1.4 — DTOs and validation implemented.

## Completed work

### Phase 1.1 — Project initialization

- Spring Boot project initialized.
- Java 21 and Maven Wrapper configured.
- Core Maven dependencies added.
- Git repository and GitHub remote configured.
- Initial project pushed to main.

### Phase 1.2 — Database configuration

- MySQL installed and configured locally.
- `smart_support` database created.
- `application.properties` configured.
- Database password supplied through `DB_PASSWORD`.
- Application startup and database connectivity verified by the developer.
- Configuration committed and pushed.

### Phase 1.3 — Persistence layer

Created entities:
- User
- Ticket
- TicketMessage
- TicketHistory

Created enums:
- Role: CUSTOMER, AGENT, ADMIN
- TicketStatus: OPEN, IN_PROGRESS, RESOLVED, CLOSED
- TicketPriority: LOW, MEDIUM, HIGH, URGENT

Created repositories:
- UserRepository
- TicketRepository
- TicketMessageRepository
- TicketHistoryRepository

Verification:
- Maven clean compile: BUILD SUCCESS.
- MySQL tables confirmed: users, tickets, ticket_messages, ticket_history.
- Detailed schema constraints and repository operations not yet independently tested.
- No sample data inserted.
- Developer confirmed the persistence changes were committed and pushed.

### Phase 1.4 — DTOs and validation

- Added seven request records with Jakarta validation and four response records with relationship IDs and no passwords.
- Actor IDs stay outside request bodies. Ticket creation accepts an omitted priority.
- Internal user creation requires a 12–255 character password, excluded from JSON output and record logging.
- Maven Wrapper clean compile passed for 23 Java sources on Java 21. Runtime validation and serialization were not tested.

## Technical decisions

- Conventional package-by-layer layered monolith.
- Long primary keys with IDENTITY generation.
- Unidirectional, lazy-loaded ManyToOne relationships.
- String-based enum persistence.
- Hibernate-managed timestamps.
- Ticket defaults: OPEN status and MEDIUM priority.
- Ticket assignment is optional.
- Paginated ticket repository queries.
- Chronological message and history retrieval.
- Automatic ticket status history recording deferred to the service layer.
- Password encoding and authentication to be implemented securely.

## Development roadmap

- [x] Phase 1.1 — Project initialization
- [x] Phase 1.2 — MySQL configuration
- [x] Phase 1.3 — Persistence layer implementation
- [x] Phase 1.4 — DTOs and validation
- [ ] Phase 1.5 — Services and business logic
- [ ] Phase 1.6 — REST controllers
- [ ] Phase 1.7 — Global exception handling
- [ ] Phase 1.8 — CRUD API testing
- [ ] Phase 2 — Spring Security and JWT
- [ ] Phase 3 — Spring AI with Gemini
- [ ] Phase 4 — JUnit 5 and Mockito
- [ ] Phase 5 — Kafka
- [ ] Phase 6 — Swagger/OpenAPI
- [ ] Phase 7 — Docker
- [ ] Phase 8 — Final project polishing

## Known limitations

- Business logic and HTTP endpoints are not implemented.
- Authentication and authorization are not implemented.
- No automated tests have been written.
- Hibernate schema update is used for local development.
- Codex cannot perform database startup verification unless DB_PASSWORD is available in its execution environment.

## Next task

Phase 1.5 — Services and business logic.

Await explicit implementation instructions before proceeding.
