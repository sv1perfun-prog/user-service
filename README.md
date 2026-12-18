# user-service

Manages users, registration, login and Bearer access tokens (JWT, HS256). Other services validate tokens through this service.

- Stack: Java 25, Spring Boot 4.1, Spring Security, Spring Data JPA, Liquibase, PostgreSQL 18
- Port: `8080` inside the container, `8091` on the host (`8081` is often used by other local tools)
- Database: `users` (schema managed by Liquibase in `src/main/resources/db/changelog/`)

## Structure

| Package | Contents |
|---------|----------|
| `domain` | Models, repository ports, domain exceptions |
| `application` | Pure Java, no Spring: service interfaces, their plain implementations, ports (`application/port`) and input and output records (`application/dto`) |
| `infrastructure` | Port adapters (JPA with MapStruct mappers, JWT, SMTP, Google, BCrypt), security, bean wiring (`config`) and the transaction aspect (`transaction`) |
| `interfaces/rest` | Controllers, facades, REST DTOs, MapStruct mappers |

Controllers call only facades. A facade calls one or more services and maps the results to REST DTOs.

Transactions are not declared in `application`. One aspect (`TransactionAspect`) wraps every method of the `*Service` interfaces; methods marked `@ReadOnly` get a read-only transaction.

## Endpoints

| Method | Path | Auth | Purpose |
|--------|------|------|---------|
| POST | `/api/auth/register` | no | Create an unconfirmed user (password and `confirmPassword`) and send the confirmation email |
| POST | `/api/auth/verify-email` | no | Confirm the email with the token from the link |
| POST | `/api/auth/resend-verification` | no | Send the confirmation email again (always 202) |
| POST | `/api/auth/login` | no | Get an access token (403 until the email is confirmed) |
| POST | `/api/auth/google` | no | Sign in or sign up with a Google ID token |
| POST | `/api/auth/forgot-password` | no | Send a password reset email (always 202) |
| POST | `/api/auth/reset-password` | no | Set a new password with the token from the email |
| POST | `/api/auth/change-password` | Bearer | Change the password (current password required) |
| GET | `/api/auth/validate` | Bearer | Check a token, returns `userId` and `role` (used by other services) |
| GET | `/api/users/me` | Bearer | Current user |
| GET | `/actuator/health` | no | Health check |

## Roles

Every user has a role: `USER` or `ADMIN`. Emails listed in `APP_AUTH_ADMIN_EMAILS` (comma-separated, `sv1perfun@gmail.com` by default) get `ADMIN`, everyone else gets `USER`. The role is put into the access token (claim `role`) and returned by `/api/auth/validate` and `/api/users/me`. An admin email is promoted on the next login, so the list can change after the account exists. Roles are never taken away automatically.

## Email confirmation and password reset

- Registration creates an account that cannot log in until the email is confirmed. The link in the email opens `${APP_FRONTEND_BASE_URL}/verify-email?token=...` and the frontend sends the token to `POST /api/auth/verify-email`. Links expire after `APP_AUTH_EMAIL_VERIFICATION_TTL_HOURS` (24).
- "Forgot password" sends `${APP_FRONTEND_BASE_URL}/reset-password?token=...`. The frontend sends the token and the new password to `POST /api/auth/reset-password`. Links expire after `APP_AUTH_PASSWORD_RESET_TTL_MINUTES` (60) and work once. Resetting also confirms the email.
- Tokens are random and stored only as SHA-256 hashes. A new link replaces the previous one.
- Users that existed before this feature are marked as confirmed by the migration.
- Locally, emails go to the Mailpit container, inbox at http://localhost:8025. Set `SPRING_MAIL_*` for a real SMTP server.

## Google sign-in

The frontend gets an ID token from Google Identity Services and sends it to `POST /api/auth/google` as `{"idToken": "..."}`. The service checks the signature, issuer, expiry and that the token was issued for `GOOGLE_CLIENT_ID`. Google sign-in is disabled while `GOOGLE_CLIENT_ID` is empty.

- A new Google user is created with a confirmed email, no password and no birth date.
- If an account with the same email exists, it is linked to the Google account. If that account was never confirmed, its password is removed, because someone else may have created it.
- A Google-only user sets a password with the "forgot password" flow.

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

## Access tokens

Tokens are stateless JWTs signed with HMAC-SHA256 and are not stored in the database. A token stays valid until it expires (`APP_AUTH_TOKEN_TTL_HOURS`, 24 by default).

The service does not start without `APP_AUTH_JWT_SECRET`, a Base64 key of at least 32 bytes. Put it in the `.env` file in the project root, which Git ignores. Docker Compose and local runs both read it from there.

```bash
echo "APP_AUTH_JWT_SECRET=$(openssl rand -base64 48)" >> .env
```

Changing the key invalidates all issued tokens.

## Example

```bash
curl -X POST http://localhost:8091/api/auth/register -H "Content-Type: application/json" \
  -d '{"email":"ann@example.com","password":"password123","confirmPassword":"password123","fullName":"Ann Lee","birthDate":"1995-05-10"}'

curl -X POST http://localhost:8091/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"ann@example.com","password":"password123"}'
```
