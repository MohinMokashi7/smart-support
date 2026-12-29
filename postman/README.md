# Smart Support API collection

Run the complete Postman v2.1 collection in order. It covers all 12 REST operations in 78 requests with 290 named tests and 510 comparisons per successful iteration.

**Every successful iteration leaves two tickets, two messages and five history entries in MySQL.** The primary ticket ends closed. The control ticket stays open. Interrupted runs can also leave records. There is no cleanup or delete request. Use only a local test database.

## Prerequisites

- Start Smart Support with its existing MySQL configuration at `http://localhost:8080`. Keep database credentials outside Postman.
- Use a current Postman desktop app with Collection Runner and `pm.execution.skipRequest()` support.
- Confirm the following users exist. Adjust the collection variables if the local IDs differ. Use distinct positive numeric IDs.

| Role | Variables and defaults |
| --- | --- |
| CUSTOMER | `customerId` = 1, `secondCustomerId` = 2 |
| AGENT | `agentId` = 3, `secondAgentId` = 4 |
| ADMIN | `adminId` = 5 |

## Import and run

1. In Postman, choose **Import** and select `Smart-Support.postman_collection.json`.
2. Open **Smart Support | CRUD API** and review **Variables**. Keep `baseUrl` without a trailing slash. Select **No environment** and use no data file to avoid variable overrides.
3. Run the entire collection in the Collection Runner. Select all seven folders in saved order, one iteration, without parallel execution. Keep scripts enabled.
4. Check that all 78 requests ran and all 290 tests passed. Inspect the first failing request and its response before investigating downstream failures. Restart from the beginning after any interruption.

The first request generates a GUID and clears old IDs. The two creation responses populate `ticketId` and `otherTicketId`. A run-local guard skips primary-ticket requests if the captured ID is unavailable or mismatched. Running individual folders or sending isolated requests bypasses the intended setup. Variable persistence between runs is unnecessary.

Ticket creation, status changes and messages use the temporary, untrusted `X-User-Id` header. It provides no authentication. Negative cases intentionally omit or invalidate it.

## Coverage

| Folder | Checks |
| --- | --- |
| 01 | User roles, public fields, pagination, ascending sort and invalid IDs |
| 02 | Default and explicit priority, OPEN status, retrieval, descending sort, page boundaries and size limits |
| 03 | Persisted title, description, assignment and priority changes |
| 04 | Invalid IDs, enums, headers, roles, conflicting filters, field validation and unchanged ticket state |
| 05 | Customer and agent messages, sender checks, chronological retrieval and rejected writes |
| 06 | All four filters, valid transitions including reopening, invalid transitions, automatic history and actor IDs |
| 07 | Closed-ticket restrictions and final ticket, message and history readbacks |

## Limitations

- Avoid concurrent ticket creation. The pagination checks expect the two new tickets to be the newest by ID. No existing ticket IDs or global counts are required.
- Negative cases reserve ID `-1` and the unlikely positive user ID `8999999999999999` as absent. Keep `missingUserId` and `invalidActor` at their supplied values.
- Exact error messages reflect the current exception handler. The collection does not exercise authentication, concurrent updates, database rollback under failure or user creation.
