# Java Web Testing

Unit, controller and database integration tests for a Spring Boot venue reservation application.

## Testing scope

This team course project extends the SoftwareTestingDemo Spring Boot application. It tests venue reservations, messages, news, orders and account management.

- `src/test/java/com/demo/service/` contains service tests.
- `src/test/java/com/demo/controller/` contains controller tests.
- `src/test/java/com/demo/integration/` contains the additional database-backed tests from the working copy.

## Database setup

The Maven project targets Java 8. Use an isolated MySQL database. The application reads `DB_USER` and `DB_PASSWORD`. The integration profile reads `TEST_DB_USER` and `TEST_DB_PASSWORD`, with the host, port and database name configured in `src/test/resources/application-integration.yml`.

**The integration fixture drops and recreates test tables. Use a disposable test database with a dedicated account.** Review the profile before running the Maven tests.

`schema.sql` contains only the application table definitions. The original database dump, local connections, real records and test reports are omitted. The integration fixture contains synthetic users.
