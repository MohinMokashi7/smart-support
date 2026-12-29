# Smart Support — Project Status

Last updated: 2026-12-29

## Current phase

**Phase 2 — Spring Security and JWT is complete.** Phase 3A is next.

## Completed work

### Phase 2.11 — Automated Postman security and CRUD integration testing

- Added [Smart Support - Security and CRUD API](postman/Smart-Support-Security-and-CRUD.postman_collection.json) and [local setup and runner instructions](postman/SECURITY.md). The 12 folders cover all 15 operations. The original Phase 1 collection checksum is unchanged.
- Validated the v2.1 JSON schema and parsed 265 scripts. Newman ran two consecutive iterations on the same isolated H2 database with BCrypt staff fixtures. Both passed all 169 requests and 734 tests each (338 requests and 1,468 tests total). Maven Wrapper clean compile passed.
- The developer ran all 169 requests in Postman Collection Runner against the local MySQL-backed application. All 734 assertions passed with 0 failures, 0 errors and 0 skipped assertions. Execution took 21.976 seconds with a 37 ms average response time.
- The collection now accepts 6–72 character local test passwords. Expired and specially signed JWT checks stay in backend verification.

### Phase 2.10 — Consistent Spring Security errors

- Consolidated authentication failures, access denials and JSON serialization in one `SecurityExceptionHandler` bean shared by the filter chain and MVC. It uses the injected ObjectMapper, existing ErrorResponse format and Spring's bearer handlers for sanitized challenges. Login retains its generic invalid-credentials response.
- After refactoring, Maven Wrapper clean compile and all 106 isolated H2 HTTP requests passed. Checks covered 48 JSON errors, bearer challenges, login failures, access denials, validation, missing resources and conflicts. Temporary endpoints exercised invalid_request and unexpected-error redaction.

### Phase 2.9B — Role-based authorization and ticket ownership

- Enabled method security and verified the JWT identity and role against the stored account. See README for permissions and client changes. Ticket mutations check ownership or assignment under the existing write lock. List queries constrain rows and totals in the database.
- Maven Wrapper clean compile passed. A temporary loopback server using H2, real JPA repositories and JWTs passed 96 HTTP requests covering auth, role and resource checks, spoofed identity inputs, history actors, pagination, lifecycle, stale roles and deleted accounts. An overlapping reassignment denied the former agent's priority update. No development records were touched.

### Phase 2.9A — Stateless JWT bearer authentication

- Protected requests use Spring Security's JWT resource server. Login still uses the DAO authentication manager. HTTP Basic, form login, logout and CSRF are disabled. Authentication is stateless and uses the Authorization header.
- Tokens must contain one exact role name from the Role enum. The converter adds the ROLE_ prefix. `GET /api/auth/me` looks up the signed subject email and returns UserResponse.
- Maven Wrapper clean compile passed. A temporary loopback server with a stand-in repository verified public JSON registration and login, bearer access, all three authorities, safe profile lookup despite conflicting identity inputs, and no session cookies. Missing, malformed, expired, incorrectly signed and invalid-claim tokens and Basic credentials returned 401.

### Phases 2.7–2.8 — JWT infrastructure, customer registration and login

- Added Spring Security's resource server starter, Nimbus HS256 signing and validation, and public JSON registration and login. See README for `JWT_SECRET` setup.
- Registration normalizes email, assigns CUSTOMER, checks the local 6–72 character policy and 72 UTF-8 byte limit, and hashes once. Existing non-BCrypt development users were left unchanged.
- Maven Wrapper clean compile passed. A temporary loopback server with a stand-in repository verified customer-only registration, duplicate and invalid input handling, login success and failures, no-store, Basic access, CSRF and rejection of bearer-only access.
- A temporary key verified token round trips, 900-second lifetime and rejection of invalid signatures, wrong issuer or audience, blank subject, missing or expired expiration and future timestamps.

### Phases 2.3–2.5 — Database-backed HTTP Basic authentication

- The filter chain uses a ProviderManager and DaoAuthenticationProvider with BCrypt. CustomUserDetailsService loads users by email and maps their role to a ROLE_ authority. Removed temporary security TRACE logging.
- Isolated authentication checks passed for all three roles and the BCrypt byte limit. Live verification was deferred until registration.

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
- Phase 2.9B removed the temporary `X-User-Id` header requirement.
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
- Maven Wrapper clean compile passed for 36 Java sources on Java 21. Git whitespace checks found no errors. HTTP verification followed in Phase 1.8.

### Phase 1.8 — CRUD API testing

- Added a Postman v2.1 collection and [run instructions](postman/README.md) covering all 12 REST operations, validation, transitions, filters, chronology and failed-write readbacks.
- Parsed the JSON, checked script syntax and reviewed variable dependencies. Maven Wrapper clean compile passed.
- A temporary dependency-free Node runner executed the saved requests and scripts twice against localhost using the subset of Postman APIs used by this collection. Each run passed 78 requests, 290 named tests and 510 comparisons.
- Runs created tickets 4–5 and 6–7, four messages and ten history entries in total. Records were retained. No existing tickets were targeted for updates.
- Native Postman import and Collection Runner execution remain pending.

### Final Verification

- Native Postman collection execution: PASSED.
- All 78 HTTP requests executed successfully.
- All 290 automated test cases passed with zero failures.
- All 12 existing REST operations covered.
- Two previous live executions using the temporary Node.js runner also passed.
- Maven clean compile: BUILD SUCCESS.

Phase 1.8 API testing is complete. Final database verification is pending.

### Phase 2.2.1 — Spring Security dependency and default behavior (complete)

- Added `spring-boot-starter-security` to `pom.xml`. Spring Boot 3.5.16 manages Spring Security 6.5.11.
- Maven Wrapper clean compile passed for 36 Java sources on Java 21.
- Developer verified HTTP 401 for GET requests with missing or incorrect Basic credentials and HTTP 200 with an existing user returned for correct credentials.

### Phase 2.2.2 — Custom SecurityFilterChain (complete)

- Developer reported Phase 2.2 runtime verification complete. The custom chain uses HTTP Basic without form login, permits ERROR dispatches and preserves default CSRF and session behavior.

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
- The authenticated account supplies ticket creators, history actors and message senders.

## Development roadmap

- [x] Phase 1.1 — Project initialization
- [x] Phase 1.2 — MySQL configuration
- [x] Phase 1.3 — Persistence layer implementation
- [x] Phase 1.4 — DTOs and validation
- [x] Phase 1.5 — Services and business logic
- [x] Phase 1.6 — REST controllers
- [x] Phase 1.7 — Global exception handling
- [x] Phase 1.8 — CRUD API testing
- [x] Phase 2 — Spring Security and JWT
- [ ] Phase 3 — Spring AI with Gemini
- [ ] Phase 4 — JUnit 5 and Mockito
- [ ] Phase 5 — Kafka
- [ ] Phase 6 — Swagger/OpenAPI
- [ ] Phase 7 — Docker
- [ ] Phase 8 — Final project polishing

## Known limitations

- Concurrent MySQL inserts, locking and forced transaction rollback remain unverified.
- JUnit and Mockito tests are deferred.
- Hibernate schema update is used for local development.
- Codex cannot perform database startup verification unless DB_PASSWORD is available in its execution environment.

## Next task

Phase 3A is the next development phase.

Await explicit implementation instructions before proceeding.
