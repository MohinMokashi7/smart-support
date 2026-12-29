# Smart Support - Security and CRUD API

Run [the Phase 2.11 collection](Smart-Support-Security-and-CRUD.postman_collection.json) in order. Each successful iteration runs **169 requests and 734 tests** across 12 folders. It covers all 15 REST operations. The original Phase 1 collection is separate.

**Use a disposable local test database.** Each full run retains two new customers, two tickets, three messages and seven history rows. Interrupted runs may retain partial data. The collection has no cleanup requests. Never run it against production or shared development data.

## 1. Start an isolated backend

1. In MySQL Workbench, connect to a local test server with an account authorized to create schemas. Run `CREATE DATABASE smart_support_security_test;` once. If the name already exists, verify that it is your disposable schema before continuing. Do not reuse the regular `smart_support` schema.
2. Use a dedicated IntelliJ run configuration for `SmartSupportApplication`. Under **Run → Edit Configurations**, set these environment variables for that run only. Keep the configuration private.

   | Variable | Value |
   | --- | --- |
   | `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3306/smart_support_security_test` |
   | `SPRING_DATASOURCE_USERNAME` | Your local test database user with access to the test schema |
   | `DB_PASSWORD` | The test database user's password |
   | `JWT_SECRET` | A private Base64 key generated as described in the [runtime instructions](../README.md#runtime-configuration) |

3. Alternatively, use a fresh PowerShell window with the test user's `DB_PASSWORD` already supplied privately. Set `$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/smart_support_security_test'` and `$env:SPRING_DATASOURCE_USERNAME` for that session, then run the README's key-generation and startup block in the same window.
4. Stop any other Smart Support instance on port 8080. Start the test configuration. Hibernate creates the tables. In Workbench run `SELECT COUNT(*) FROM smart_support_security_test.users;` and expect zero on first setup. Check the backend's selected schema before sending requests. Keep the backend running throughout the collection.

Never put database credentials or JWT signing keys in Postman. The server alone signs access tokens.

## 2. Import and set three private passwords

1. In the Postman desktop app choose **Import → Files** and open `postman/Smart-Support-Security-and-CRUD.postman_collection.json`. Use a version that supports `pm.execution.skipRequest()`.
2. Open **Environments**, create **Smart Support Local Test** and select it in the environment picker. Create these three variables as **Secret** values. Generate a different random password for each with a password manager. Use 6–72 ASCII letters, digits, underscores or hyphens for this fixture. Enter only local values. Leave shared values blank and never share or export this environment.

   | Local variable | Test account | Required role |
   | --- | --- | --- |
   | `agentPassword` | `ss-agent@example.invalid` | AGENT |
   | `secondAgentPassword` | `ss-secondagent@example.invalid` | AGENT |
   | `adminPassword` | `ss-admin@example.invalid` | ADMIN |

3. Open the collection's **Variables** tab. Leave `baseUrl` at `http://localhost:8080` or use the local test port with `localhost` or `127.0.0.1`. Use an explicit port and no trailing slash. Leave all token and ID placeholders blank. Do not create matching environment or global variables. No data file is needed.
4. Customer 1 and Customer 2 need no manual setup. Each iteration generates two unique emails and random run-local passwords, registers them through the API and signs them in. Both must receive CUSTOMER even if a request includes another role.

## 3. Prepare staff once in the new test schema

Skip this section on repeat runs. Legacy users with non-BCrypt passwords are unsuitable for these checks. Leave them untouched.

1. Open a separate, unsaved Postman request with the local test environment selected. Choose **POST**, enter `http://localhost:8080/api/auth/register` (adjust the port if necessary), choose **No Auth**, then **Body → raw → JSON**.
2. Send these three bodies individually. The application hashes each password with BCrypt. Each response must return **201**, role **CUSTOMER** and a new ID. Note the three IDs for the one-time SQL step. If any request returns 409, stop and check the schema. Never promote an account you did not just create.

   ```json
   {"name":"Test Agent One","email":"ss-agent@example.invalid","password":"{{agentPassword}}"}
   ```

   ```json
   {"name":"Test Agent Two","email":"ss-secondagent@example.invalid","password":"{{secondAgentPassword}}"}
   ```

   ```json
   {"name":"Test Admin","email":"ss-admin@example.invalid","password":"{{adminPassword}}"}
   ```

3. In the same Workbench connection, replace each `NULL` below with the corresponding new numeric ID. Run the block manually. It changes only the roles of the three matching test accounts. No password is written by SQL.

   ```sql
   USE smart_support_security_test;
   SET @first_agent = NULL;
   SET @second_agent = NULL;
   SET @test_admin = NULL;

   START TRANSACTION;
   UPDATE smart_support_security_test.users
   SET role = CASE WHEN id = @test_admin THEN 'ADMIN' ELSE 'AGENT' END
   WHERE role = 'CUSTOMER' AND (
       (id = @first_agent AND email = 'ss-agent@example.invalid') OR
       (id = @second_agent AND email = 'ss-secondagent@example.invalid') OR
       (id = @test_admin AND email = 'ss-admin@example.invalid')
   );
   SELECT ROW_COUNT() AS changed_rows;
   SELECT id, email, role FROM smart_support_security_test.users
   WHERE id IN (@first_agent, @second_agent, @test_admin);
   ```

4. Confirm exactly three changed rows and the expected emails and roles. In that connection run `COMMIT;` only if everything matches. Otherwise run `ROLLBACK;` and check the setup. The collection discovers staff IDs through login and `/api/auth/me` automatically.

## 4. Run and interpret results

1. Select **Smart Support - Security and CRUD API → Run**. Choose a manual Collection Runner run, the local test environment, one iteration, no delay and no data file. Leave all 12 folders and all requests selected in saved order. Leave scripts enabled. Disable variable persistence, response persistence and automatic redirects where offered. Avoid concurrent ticket creation because admin sorting tests check the newest two IDs.
2. Start the run. The first request resets run-local values. Login responses populate the five token variables. Registration, profile and ticket responses populate the IDs. Ticket requests require IDs recorded during this run. Never paste a token or supply an actor ID. Finish within the default 15-minute token lifetime.
3. Expect **169 executed requests, 734 passed tests, zero failures and zero skips**. Many requests deliberately expect 400, 401, 403, 404, 409 or 415. Judge these by their test results. Do not share response bodies, console dumps or run exports containing credentials or tokens.
4. Investigate the first failed or skipped request. Fix the cause and run again from folder 01. A failed setup can cause many dependent failures.

| Symptom | What to check |
| --- | --- |
| No requests or skipped requests | Check the local URL, environment selection, password format and scripts. A missing run marker or unverified ticket ID prevents dependent requests. |
| Staff login returns 401 | Confirm the three credentials, schema and successful registration. Old non-BCrypt rows cannot authenticate. |
| Profile role mismatch or unexpected 403 | Verify the SQL transaction was committed against the test schema. Start a new run to get fresh tokens. |
| Unexpected 401 later in the run | Check for backend restarts, key rotation or expired tokens. Restart the full run. |
| Unexpected ticket order or counts | Check for concurrent writers, stale variables or skipped ticket creation. Customers are new each run. Staff can retain assignments from prior runs. |
| Validation or error format failure | Compare the first failing assertion with the status, JSON fields and bearer challenge. Verify the backend includes Phase 2.10. |

The collection checks missing and malformed tokens through normal HTTP requests. Specially signed and expired token cases remain in isolated backend verification.
