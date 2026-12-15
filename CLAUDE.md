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

## Git and pull requests

- Follow the Git and pull request rules of the root `CLAUDE.md` of the repository
  (branch names, commit message format, one commit per push, PR title and body).
- Communicate with GitHub only through the GitHub MCP server.
- Never create a commit until the user has confirmed the commit message and explicitly given permission to commit. Offering options or having a message suggested does not count as permission.
