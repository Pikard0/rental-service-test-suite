# Rental Service Test Suite

Automated test suite for a rental-service system. The project demonstrates unit, integration, API-mocking and database-oriented testing practices in Java.

## Test coverage

- JUnit 5 test cases;
- Mockito-based unit tests;
- WireMock HTTP stubs;
- Flyway database migrations;
- PostgreSQL integration tests with Testcontainers;
- Awaitility for asynchronous assertions.

## Requirements

- JDK 21+
- Maven 3.9+
- Docker Desktop for the Testcontainers and regression suites

## Run

```bash
mvn test
```

Run the regression profile when Docker is available:

```bash
mvn -Pregression test
```

Copy `.env.example` to `.env` and provide local database values when a test requires an external PostgreSQL instance. Never commit real credentials.
