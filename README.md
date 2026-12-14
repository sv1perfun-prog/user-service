# user-service

Manages users, registration, login and Bearer access tokens. Other services validate tokens through this service.

- Stack: Java 25, Spring Boot 4.1, Spring Security, Spring Data JPA, Liquibase, PostgreSQL 18
- Port: `8080` inside the container, `8091` on the host (`8081` is often used by other local tools)
- Database: `users` (schema managed by Liquibase in `src/main/resources/db/changelog/`)

## Endpoints

| Method | Path | Auth | Purpose |
|--------|------|------|---------|
| POST | `/api/auth/register` | no | Create a user |
| POST | `/api/auth/login` | no | Get an access token |
| GET | `/api/auth/validate` | Bearer | Check a token (used by other services) |
| GET | `/api/users/me` | Bearer | Current user |
| GET | `/actuator/health` | no | Health check |

## Run with Docker

From the project root (see `.env.example` for overrides):

```bash
docker compose up --build user-db user-service
```

## Run locally without Docker

1. Start PostgreSQL with database `users`, user `users`, password `users` on port `5433`.
2. Run the service:

```bash
./mvnw spring-boot:run
```

Every property can be overridden with an environment variable, for example `SPRING_DATASOURCE_URL`, `APP_AUTH_TOKEN_TTL_HOURS` or `APP_CORS_ALLOWED_ORIGINS`.

## Example

```bash
curl -X POST http://localhost:8091/api/auth/register -H "Content-Type: application/json" \
  -d '{"email":"ann@example.com","password":"password123","fullName":"Ann Lee","birthDate":"1995-05-10"}'

curl -X POST http://localhost:8091/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"ann@example.com","password":"password123"}'
```
