# Auth Service

Production-like Spring Boot authentication service with JWT access tokens, persisted refresh tokens, PostgreSQL persistence, Swagger UI, Docker setup, and CI.

## Features

- User registration and login
- JWT access tokens
- Persisted and rotated refresh tokens
- Current-user endpoint
- Admin-only user listing endpoint
- BCrypt password hashing
- Global exception handling
- Swagger/OpenAPI docs
- Docker Compose setup for local development
- GitHub Actions CI

## Stack

- Java 21
- Spring Boot 3.5
- Spring Security
- Spring Data JPA
- PostgreSQL
- springdoc OpenAPI
- JUnit + MockMvc + H2

## API

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `GET /api/users/me`
- `GET /api/users` (admin only)

Swagger UI: `/swagger-ui.html`

## Local Run

1. Copy values from `src/main/resources/application-example.yml` into your environment or rely on defaults.
2. Start PostgreSQL:
   ```bash
   docker compose up postgres -d
   ```
3. Run the app:
   ```bash
   ./mvnw spring-boot:run
   ```

## Bootstrap Admin

Set these variables to create an admin on startup:

- `BOOTSTRAP_ADMIN_EMAIL`
- `BOOTSTRAP_ADMIN_FULL_NAME`
- `BOOTSTRAP_ADMIN_PASSWORD`

## Test

```bash
./mvnw test
```

## Docker

```bash
docker compose up --build
```
