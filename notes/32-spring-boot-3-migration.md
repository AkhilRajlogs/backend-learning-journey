# Spring Boot 3 Migration

## 1. Introduction

Spring Boot 3 is a major release built on Spring Framework 6. It introduces important platform changes and requires applications to adopt newer Java and Jakarta EE standards.

### Why migrate to Spring Boot 3?

1. **Modern Java support**
   - Requires Java 17 or later.
   - Supports modern Java language features and APIs.
   - Provides compatibility with newer Java ecosystem libraries.

2. **Modern framework architecture**
   - Built on Spring Framework 6.
   - Adopts Jakarta EE APIs.
   - Updates framework and dependency compatibility.

3. **Long-term maintainability**
   - Keeps applications aligned with the evolving Spring ecosystem.
   - Helps maintain compatibility with supported libraries and platforms.

> Performance and productivity improvements should be evaluated in the context of the application and its dependencies. Not every improvement is an automatic result of changing the Spring Boot version.

---

## 2. Major Changes in Spring Boot 3

### 2.1 Java 17 Requirement

Spring Boot 3 requires Java 17 or later.

Java 17 provides modern language and platform capabilities, including:

- Records
- Sealed classes
- Pattern matching improvements
- Enhanced concurrency APIs and other JVM improvements

These are Java platform features, not features introduced by Spring Boot 3 itself.

### 2.2 Spring Framework 6

Spring Boot 3 is based on Spring Framework 6.

This brings updated framework APIs, Jakarta EE integration and compatibility requirements.

### 2.3 Jakarta EE Migration: `javax` to `jakarta`

One of the most important migration changes is the namespace transition from `javax.*` to `jakarta.*` for Jakarta EE APIs.

Examples:

| Earlier namespace | New namespace |
|---|---|
| `javax.persistence` | `jakarta.persistence` |
| `javax.validation` | `jakarta.validation` |
| `javax.servlet` | `jakarta.servlet` |
| `javax.annotation` | `jakarta.annotation` |

Example:

**Earlier:**
```java
import javax.persistence.Entity;
import javax.persistence.Id;
```

**Spring Boot 3:**
```java
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
```

Important: Do not blindly replace every `javax` import. Some Java SE packages, such as `javax.sql`, remain under the `javax` namespace.

---

## 3. Java Features Useful in Modern Spring Applications

Some Java features are particularly useful when developing Spring Boot applications.

### 3.1 Java Records

Records provide a concise way to define data carrier classes, making them useful for DTOs.

Example:

```java
public record UserDTO(String name, String email) {
}
```

The compiler automatically provides:

- Constructor
- Accessor methods
- `equals()`
- `hashCode()`
- `toString()`

Record accessors use component names, such as `name()` and `email()`, rather than conventional JavaBean getters.

Records are useful for immutable request or response DTOs when their constraints fit the application.

Note: Records were introduced in Java 16, not Spring Boot 3.

### 3.2 Constructor Injection

Constructor injection is a recommended way to provide dependencies to Spring-managed classes.

Example:

```java
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

Benefits:

- Makes dependencies explicit.
- Supports immutable dependency references using `final`.
- Improves testability.
- Avoids field injection.

Constructor injection existed before Spring Boot 3. A single constructor does not require `@Autowired` in modern Spring.

---

## 4. Null-Safety Annotations

Null-safety annotations communicate whether a parameter, field or return value is expected to be null.

Common examples include:

- `@NonNull` — indicates that a value should not be null.
- `@Nullable` — indicates that a value may be null.

These annotations help communicate contracts and support static analysis.

Important: Annotation packages and behavior depend on the library being used. These annotations do not automatically enforce null checks at runtime in every case.

---

## 5. Spring Security 6 Migration

Spring Boot 3 uses Spring Security 6.

Some older Spring Security configuration APIs have been removed or replaced.

### 5.1 WebSecurityConfigurerAdapter Removal

Earlier versions commonly used:

```java
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    // Configuration
}
```

Spring Security 6 uses component-based configuration with a `SecurityFilterChain` bean.

Example:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/user/register", "/user/login")
                .permitAll()
                .anyRequest()
                .authenticated()
            );

        return http.build();
    }
}
```

### 5.2 antMatchers() to requestMatchers()

Older configuration:

```java
http.authorizeRequests()
    .antMatchers("/public/**").permitAll()
    .anyRequest().authenticated();
```

Modern configuration:

```java
http.authorizeHttpRequests(auth -> auth
    .requestMatchers("/public/**").permitAll()
    .anyRequest().authenticated()
);
```

`antMatchers()` was removed from the modern authorization DSL. `requestMatchers()` is used instead.

### 5.3 @EnableGlobalMethodSecurity to @EnableMethodSecurity

Earlier:

```java
@EnableGlobalMethodSecurity(prePostEnabled = true)
```

Modern:

```java
@EnableMethodSecurity
```

This enables method-level security annotations such as:

```java
@PreAuthorize("hasRole('ADMIN')")
public void deleteUser(Long id) {
    // Business logic
}
```

### 5.4 Lambda-Based Configuration

Modern Spring Security configuration uses lambda-based DSL methods.

Instead of relying on older chained configuration styles, configure authorization, CSRF, session management and other settings using the newer DSL.

The old `.and()` chaining style is no longer used in the same way.

---

## 6. Bean Validation Migration

Bean Validation APIs also moved from the `javax.validation` namespace to `jakarta.validation`.

Example:

**Earlier:**
```java
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
```

**Spring Boot 3:**
```java
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
```

Common validation annotations include:

| Annotation | Purpose |
|---|---|
| `@NotNull` | Value must not be null |
| `@NotBlank` | String must contain at least one non-whitespace character |
| `@NotEmpty` | Value must not be empty |
| `@Min` | Numeric value must be at least the specified minimum |
| `@Max` | Numeric value must not exceed the specified maximum |
| `@Valid` | Triggers validation of an object |

Example:

```java
public record UserDTO(
    @NotBlank String name,
    @NotBlank @Email String email,
    @Min(18) @Max(100) int age
) {
}
```

Controller example:

```java
@PostMapping("/users")
public ResponseEntity<UserDTO> createUser(
        @Valid @RequestBody UserDTO userDTO) {

    return ResponseEntity.ok(userDTO);
}
```

Ensure that the appropriate validation dependency is included in the project.

---

## 7. Migration Checklist

When migrating an existing Spring Boot 2 application to Spring Boot 3, review the following:

1. **Java version**
   - Upgrade to Java 17 or later.

2. **pom.xml**
   - Update the Spring Boot parent or dependency management version.
   - Review third-party dependency compatibility.
   - Update incompatible libraries.

3. **Jakarta namespace**
   - Replace applicable `javax.*` imports with `jakarta.*`.
   - Check persistence, validation and servlet APIs.

4. **Spring Security**
   - Remove `WebSecurityConfigurerAdapter`.
   - Replace `antMatchers()` with `requestMatchers()` where applicable.
   - Replace `@EnableGlobalMethodSecurity` with `@EnableMethodSecurity`.
   - Migrate older chained configuration to the lambda-based DSL.

5. **Testing**
   - Run unit and integration tests.
   - Verify authentication, authorization and validation behavior.

6. **Application verification**
   - Compile and run the application.
   - Test existing REST endpoints.
   - Check database connectivity and third-party integrations.

---

## 8. Quick Recall

| Topic | Key Point |
|---|---|
| Minimum Java version | Java 17 |
| Framework | Spring Framework 6 |
| Namespace migration | Applicable `javax.*` APIs to `jakarta.*` |
| Security adapter | `WebSecurityConfigurerAdapter` removed |
| URL authorization | `antMatchers()` replaced by `requestMatchers()` |
| Method security | `@EnableGlobalMethodSecurity` replaced by `@EnableMethodSecurity` |
| Modern configuration | Lambda-based DSL |
| DTOs | Java records can simplify immutable data carriers |
| Dependency injection | Constructor injection is recommended |
| Validation | Use `jakarta.validation` APIs |

**Key Takeaway:** Spring Boot 3 migration is primarily about adopting Java 17+, Spring Framework 6, Jakarta EE namespaces and compatible dependency and security configurations. Always verify application behavior after migration rather than treating it as a simple version-number update.