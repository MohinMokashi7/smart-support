# Smart Support — Project Status

Last updated: 2026-12-20

## Current phase

Phase 1.7 — Global exception handling implemented.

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
- Developer confirmed Phase 1.4 was committed and pushed.

### Phase 1.5 — Services and business logic

- UserService supports read-only ID and email lookup and paginated listing.
- TicketService creates tickets for customers, filters paginated results, edits details, assigns agents and updates priority and status.
- Allowed transitions are OPEN → IN_PROGRESS → RESOLVED → CLOSED and RESOLVED → IN_PROGRESS. Closed tickets reject edits and messages.
- TicketMessageService checks the sender and ticket before adding messages. Messages and status history are retrieved chronologically.
- Added exceptions for missing resources, business rule violations and invalid transitions.
- Maven Wrapper clean compile passed for 30 Java sources on Java 21. Runtime behavior, locking and rollback remain unverified.
- Developer reviewed, committed and pushed Phase 1.5.

### Phase 1.6 — REST controllers

Four constructor-injected controllers validate request bodies and delegate to services. Successful creation returns HTTP 201. Reads and updates return HTTP 200 with response DTOs.

| Method | Path |
| --- | --- |
| GET | `/api/users`, `/api/users/{id}` |
| GET, POST | `/api/tickets` |
| GET, PUT | `/api/tickets/{id}` |
| PATCH | `/api/tickets/{id}/assign`, `/api/tickets/{id}/status`, `/api/tickets/{id}/priority` |
| GET, POST | `/api/tickets/{id}/messages` |
| GET | `/api/tickets/{id}/history` |

- Users and tickets use Pageable with a default size of 20 and maximum of 100.
- Ticket listing supports one optional filter among `creatorId`, `assignedAgentId`, `status` and `priority`. Combining filters returns HTTP 400.
- Ticket creation, status changes and message creation require `X-User-Id`. This temporary client-supplied header is untrusted. Replace it with the authenticated principal during Spring Security implementation.
- Maven Wrapper clean compile passed for 34 sources on Java 21. Git whitespace checks passed. HTTP behavior remains untested.
- Git checkpoint: local `main` and the remote-tracking ref `origin/main` both pointed to `0a0a6d6` (`controllers`) at the start of Phase 1.7.

### Phase 1.7 — Global exception handling

GlobalExceptionHandler centralizes REST errors using Spring MVC advice. ErrorResponse includes a UTC timestamp, HTTP status, reason, safe message and request URI. Body validation includes the first safe message per invalid field. Empty fieldErrors are omitted.

| HTTP status | Exceptions |
| --- | --- |
| 400 | BusinessRuleException, MethodArgumentNotValidException, ConstraintViolationException, HandlerMethodValidationException |
| 400 | MissingRequestHeaderException, MissingServletRequestParameterException, MethodArgumentTypeMismatchException, HttpMessageNotReadableException |
| 404 | ResourceNotFoundException |
| 409 | InvalidTicketStatusTransitionException, DataIntegrityViolationException |
| 500 | Unexpected exceptions |

- Spring MVC supplies framework statuses and headers, including HTTP 400 for conflicting ticket filters via ResponseStatusException.
- Server error logs include status, exception type and source location without exception messages, request bodies or rejected values.
- Maven Wrapper clean compile passed for 36 Java sources on Java 21. Git whitespace checks found no errors. Runtime HTTP responses remain unverified.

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
- Services use constructor injection and map DTOs inside transactions. Reads default to read-only.
- Ticket edits and message creation acquire a pessimistic write lock on the ticket before checking its status.
- TicketHistoryService requires the existing status update transaction to record each transition.
- Actor IDs are lookup inputs only. User creation, password encoding and authentication await Spring Security.

## Development roadmap

- [x] Phase 1.1 — Project initialization
- [x] Phase 1.2 — MySQL configuration
- [x] Phase 1.3 — Persistence layer implementation
- [x] Phase 1.4 — DTOs and validation
- [x] Phase 1.5 — Services and business logic
- [x] Phase 1.6 — REST controllers
- [x] Phase 1.7 — Global exception handling
- [ ] Phase 1.8 — CRUD API testing
- [ ] Phase 2 — Spring Security and JWT
- [ ] Phase 3 — Spring AI with Gemini
- [ ] Phase 4 — JUnit 5 and Mockito
- [ ] Phase 5 — Kafka
- [ ] Phase 6 — Swagger/OpenAPI
- [ ] Phase 7 — Docker
- [ ] Phase 8 — Final project polishing

## Known limitations

- CRUD API verification, including error statuses and JSON payloads, is pending.
- Authentication and authorization are not implemented.
- No automated tests have been written.
- Hibernate schema update is used for local development.
- Codex cannot perform database startup verification unless DB_PASSWORD is available in its execution environment.

## Next task

Phase 1.8 — CRUD API testing.

Await explicit implementation instructions before proceeding.
