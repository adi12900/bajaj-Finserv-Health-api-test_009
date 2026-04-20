# Webhook Solver (Spring Boot)

This project implements the required startup-only workflow:

1. Generate webhook via `POST https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
2. Use the Question 1 SQL query as the final answer
3. Store the selected SQL query in memory
4. Submit `finalQuery` to returned webhook using JWT access token in `Authorization` header

## Tech Stack

- Java 17
- Spring Boot 3.3.5
- Spring WebFlux `WebClient`
- Maven Wrapper

## Startup Flow

The workflow is implemented in [src/main/java/com/example/webhooksolver/service/WebhookStartupRunner.java](src/main/java/com/example/webhooksolver/service/WebhookStartupRunner.java) and runs automatically when the app starts.

No HTTP controller/endpoint is used to trigger this process.

## Configuration

Update [src/main/resources/application.properties](src/main/resources/application.properties):

- `solver.name`
- `solver.reg-no`
- `solver.email`
- `solver.generate-webhook-url`
- `solver.fallback-submit-url`
- `solver.final-query`

Important:

- Question 1 final SQL is documented in [SQL_QUERIES.md](SQL_QUERIES.md).

## Build

```powershell
.\mvnw.cmd clean package
```

Output JAR:

- `target/webhook-solver-0.0.1-SNAPSHOT.jar`

## Run

```powershell
java -jar target/webhook-solver-0.0.1-SNAPSHOT.jar
```

## Notes

- `solver.enabled=true` runs the startup workflow.
- Tests use `solver.enabled=false` to avoid external API calls.
