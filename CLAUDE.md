# Agent instructions for user-service

These rules apply to all Java code in `user-service` (Java 25, Spring Boot 4.1).
They are the Java code style rules of the Big Tech project, copied here so they apply
to this service on its own.

## Java code style

### Final variables

- Declare every variable that is never reassigned as `final`: fields, local variables,
  method and constructor parameters, `catch` parameters and loop variables.
- Lambda parameters are not declared as `final` and do not get a type:
  write `order -> ...`, not `(final Order order) -> ...`.
- Parameters of abstract interface methods (for example repository and mapper interfaces)
  are not declared as `final`.
- Leave out `final` only where the value is reassigned or a framework requires a mutable
  field, for example in JPA entities.

### Method and constructor signatures

- The first parameter always stays on the same line as the method name, never on a line of its own.
- When a method or constructor has more than two parameters, write the rest in a column,
  one per line, aligned under the first parameter:

  ```java
  public AuthService(final UserRepository users,
                     final AccessTokenProvider tokens,
                     final PasswordEncoder passwordEncoder) {
  ```

### Records

- When a record has more than two components, write them one per line between the
  parentheses, with the closing parenthesis on its own line:

  ```java
  public record LoginResponse(
          String accessToken,
          String tokenType,
          Instant expiresAt
  ) {
  }
  ```

### String literals

- Do not use string literals in code. Declare a `static final` constant for every string,
  even if it is used only once, including values in annotations.
- Exceptions, which stay string literals and are not moved to constants:
  - the path values of controller mapping annotations (`@RequestMapping`, `@GetMapping`,
    `@PostMapping`, etc.);
  - the table name in `@Table(name = ...)` on an entity.

### Imports

- Group imports by origin, in this order, with a blank line between groups:
  1. JDK: `java.` and `javax.`;
  2. Spring: `org.springframework.`;
  3. other third-party libraries (for example `jakarta.`, `lombok.`, `org.mapstruct.`, `com.nimbusds.`);
  4. project packages: `com.bigtech.`.
- Sort the imports alphabetically within each group, in ASCII order (uppercase before lowercase, as the IDE does by default). Static imports go in their own group at the top.
- Do not use wildcard imports (`import java.util.*;`). Import each class explicitly, including JDK packages.

## Architecture and layering

### Services are interfaces

- Every service is declared as an interface in the `application` layer. Controllers, facades
  and other services depend on the interface, never on an implementation class.
- The interface fully describes the use case: its methods, command and result DTOs, and the
  exceptions it throws. Another layer must be able to use the service by reading the
  `application` package alone.
- Name the interface after the capability (`AuthService`, `EmailVerificationService`).
  Do not use an `I` prefix. Name an implementation after how it works (`JwtAuthService`,
  `DefaultEmailVerificationService`), not `*Impl`.
- An interface is required for every capability that carries business value or that another
  layer calls: login, registration, email verification, notifications, token issuing and so
  on. For example, if the service sends notifications, the notification interface must exist
  in `application`.
- A class that exists only as part of one implementation, such as a helper written for a
  specific provider or technology (an SMTP message builder, a Google token client, a JPA
  entity mapper), does not get an interface. Keep it in `infrastructure`, next to the
  implementation that uses it, and do not expose it to other layers.

### The `application` layer is pure Java

- Code in `application` imports only the JDK, `com.bigtech.` packages and, where unavoidable,
  annotation-free value libraries. It must not import `org.springframework.`, `jakarta.` or
  any other framework or infrastructure library.
- No framework annotations in `application`: no `@Service`, `@Component`, `@Transactional`,
  `@Autowired`, `@Value` and the like. Dependencies come only through constructors.
- External capabilities that the use cases need (persistence, email, tokens, identity
  providers, clocks, password hashing) are ports: interfaces in `application.port` or
  `domain.repository`, implemented in `infrastructure`.

### Where implementations live

- An implementation that needs only the JDK, the domain and ports may stay in `application`
  as a plain class without annotations.
- An implementation that depends on a framework or an external system (Spring, JPA, JWT
  libraries, SMTP, Google and so on) lives in `infrastructure`.
- All wiring is done in `infrastructure`: bean definitions in `@Configuration` classes, or
  annotations on infrastructure classes. This includes registering plain `application`
  classes as beans.
- Transactions are applied by one single aspect in `infrastructure` (for example
  `TransactionAspect`) that wraps every method of the service interfaces in `application`,
  using Spring's `TransactionTemplate` or `PlatformTransactionManager`. Do not write a
  transactional wrapper or decorator per service, and do not put `@Transactional` in
  `application`. Read-only use cases are marked with a pure-Java marker in `application`
  (for example a `@ReadOnly` annotation declared in the project), which the aspect reads.
- The dependency direction is `interfaces` → `application` ← `infrastructure`, and `domain`
  depends on nothing. `application` never depends on `infrastructure` or `interfaces`.

### Example

```java
// application: pure Java, no Spring
public interface EmailVerificationService {

    void sendVerification(User user);

    void verify(String rawToken);

    void resend(String email);
}

// infrastructure: the implementation and the wiring
@Configuration
public class ApplicationConfig {

    @Bean
    EmailVerificationService emailVerificationService(...) {
        return new DefaultEmailVerificationService(...);
    }
}

// infrastructure: one aspect for all application services
@Aspect
@Component
public class TransactionAspect {
    // wraps every call to a service interface of the application layer in a transaction
}
```

## Git and pull requests

- Follow the Git and pull request rules of the root `CLAUDE.md` of the repository
  (branch names, commit message format, one commit per push, PR title and body).
- Never create a commit until the user has confirmed the commit message and explicitly given permission to commit. Offering options or having a message suggested does not count as permission.
