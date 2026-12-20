# Interview Showcase API

A small, self-contained Spring Boot + Maven project built specifically to **demonstrate and explain**
11 common interview topics with real, runnable code — not just slides. Domain: `Author` (1) → `Book` (many).

- Java 21 language level, Spring Boot 3.3.4, Spring Cloud 2023.0.3, Maven, H2 (in-memory), JUnit 5 + Mockito + WireMock.
- Lombok 1.18.48 — `@Getter`/`@Setter`/`@Builder`/`@RequiredArgsConstructor`/`@Slf4j` across entities,
  services, and controllers (see "A note on Lombok" below for a JDK-27-specific gotcha and its fix).

## Run it

```bash
mvn spring-boot:run                                   # defaults to 'dev' profile (see application.yaml)
mvn spring-boot:run -Dspring-boot.run.profiles=dev     # explicit dev profile, seeds H2 with sample data
mvn test                                               # full suite: 19 tests, unit + slice + integration
```

Default users (HTTP Basic, in-memory): `user/user123` (role `USER`), `admin/admin123` (roles `USER`,`ADMIN`).

---

## The 12 concepts, where they live, and how to demo them

### 1. Basic project setup
- `pom.xml` — Spring Boot parent + Spring Cloud BOM, standard `src/main/java` / `src/test/java` layout.
- `ShowcaseApplication.java` — single `@SpringBootApplication` entry point, `@EnableFeignClients`,
  `@EnableConfigurationProperties(AppProperties.class)`.
- Talking point: explain `@SpringBootApplication` = `@Configuration` + `@EnableAutoConfiguration` +
  `@ComponentScan`.

### 2. Feign client integration
- `feign/ExternalRatingClient.java` — declarative HTTP client interface (`@FeignClient`, `@GetMapping`),
  pointed at JSONPlaceholder (`https://jsonplaceholder.typicode.com`) as a stand-in "external rating service".
- `feign/ExternalRatingResponse.java` — response record.
- Demo: call `GET /api/books` as `user` and point out the `externalRating` field — it's a *live* call to a
  third-party API happening inside the request.

### 3. Circuit breaker integration (Resilience4j)
- `service/RatingEnrichmentService.java` — wraps the Feign call with `@CircuitBreaker(name = "ratingService",
  fallbackMethod = "fallback")`. Config (failure-rate threshold, wait-in-open-state, sliding window) lives in
  `application.yaml` under `resilience4j.circuitbreaker.instances.ratingService`.
- Demo: `BookControllerIntegrationTest` stubs WireMock to return `500` and asserts the fallback value is used
  instead of the call failing — i.e., the circuit breaker degrades gracefully.
- Also demoable live: `GET /actuator/health` shows the circuit breaker health indicator once Actuator is
  configured to expose it.

### 4. Profiles (dev, test)
- `application.yaml` (common defaults) + `application-dev.yaml` (H2 console on, Flyway migrations
  enabled, verbose SQL) + `application-test.yaml` (Flyway disabled, test profiles manage own schema).
- Database schema and seed data via Flyway migrations in `src/main/resources/db/migration/`
  (`V1__Create_authors_table.sql`, `V2__Create_books_table.sql`, `V3__Seed_initial_data.sql`).
- Demo: `mvn spring-boot:run -Dspring-boot.run.profiles=dev` then hit `http://localhost:8080/h2-console`
  to inspect the migrated schema and seeded rows.

### 5. One endpoint, full stack + full test pyramid
- `controller/BookController.java` → `service/BookService.java` → `repository/BookRepository.java` for
  `/api/books` (GET list, GET by id, POST create).
- Tests, each at a different layer:
  - `service/BookServiceTest.java` — pure Mockito unit test, repository mocked, no Spring context.
  - `repository/BookRepositoryTest.java` — `@DataJpaTest`, real H2, proves query behavior (see #7) and
    lazy/eager fetching (see #6).
  - `controller/BookControllerTest.java` — `@WebMvcTest`, service mocked, real `SecurityConfig` imported,
    verifies HTTP status/JSON/authorization per endpoint.
  - `integration/BookControllerIntegrationTest.java` — full `@SpringBootTest` (real servlet container,
    real DB, real security), with WireMock standing in for the external Feign dependency. This is the
    "everything wired together" test.

### 6. Eager loading vs lazy loading
- `entity/Author.java` — `@OneToMany(mappedBy = "author", fetch = FetchType.LAZY)` list of books.
- `entity/Book.java` — `@ManyToOne(fetch = FetchType.EAGER)` author.
- Demo: in `BookRepositoryTest`, a test opens an `Author`, closes the persistence context, then accesses
  `author.getBooks()` outside a transaction and shows a `LazyInitializationException` — then contrasts it
  with fetching a `Book` where `book.getAuthor()` is always already populated (eager).

### 7. Query-based fetching in the repository
- `repository/BookRepository.java` has three styles:
  - **Derived query method**: `findByGenreIgnoreCase(String genre)` — Spring Data generates SQL from the
    method name.
  - **JPQL with `JOIN FETCH`**: `findAllWithAuthor()` — avoids the lazy-loading N+1 problem by eagerly
    joining in one query.
  - **Native SQL**: `findExpensiveBooksNative(BigDecimal minPrice)` — `@Query(nativeQuery = true)` for when
    JPQL can't express something (e.g., DB-specific functions).

### 8. Configuration and `@ConfigurationProperties`
- `config/AppProperties.java` — immutable `record` bound to prefix `app`, validated with
  `@Validated`/`jakarta.validation` annotations (e.g., `@NotBlank`), registered via
  `@EnableConfigurationProperties` in `ShowcaseApplication`.
- Backing values in `application.yaml` under `app.external-rating.*`.
- Talking point: contrast with `@Value("${...}")` — `@ConfigurationProperties` is type-safe, supports
  nested objects, and is validated at startup (fail fast) rather than per-usage.

### 9. Singleton pattern
- `config/AppMetricsRegistry.java` deliberately shows **two different "singletons"** in one class, which is
  a great interview talking point because people often conflate them:
  1. **Classic Gang-of-Four singleton**: private constructor + `private static final` holder instance +
     public static `getInstance()`.
  2. **Spring-managed singleton scope**: the same class is *also* registered as a Spring bean in
     `config/AppConfig.java` — Spring's default bean scope is `singleton` (one instance per
     `ApplicationContext`), which is a different mechanism achieving a similar guarantee via the container
     instead of static state.
- Demo: explain why the Spring-managed version is usually preferred in application code (testability, DI,
  no global mutable state) while the GoF version is still common in utility/logging-style classes.

### 10. Primary vs secondary bean
- `service/NotificationService.java` — interface with two implementations:
  - `service/impl/EmailNotificationService.java` — annotated `@Primary`, so it's injected wherever
    `NotificationService` is autowired without further qualification.
  - `service/impl/SmsNotificationService.java` — the secondary implementation, only selected explicitly.
- `controller/NotificationController.java` — has two constructor parameters, one plain
  (`NotificationService notificationService`, resolves to the `@Primary` email bean) and one
  `@Qualifier("smsNotificationService")`-annotated, to show both resolution paths side by side.
- Demo: `POST /api/notifications/email` vs `POST /api/notifications/sms` and show the different logger
  output (`[EMAIL]` vs `[SMS]` prefixes).

### 11. Authentication & authorization
- `security/SecurityConfig.java`:
  - **Authentication**: in-memory `UserDetailsService` with two users (`user`, `admin`), HTTP Basic via
    `.httpBasic(Customizer.withDefaults())`, `BCryptPasswordEncoder`.
  - **Authorization**, two layers:
    - **URL-based**: `authorizeHttpRequests` rules in the security filter chain (e.g., actuator endpoints
      open, everything else requires authentication).
    - **Method-level**: `@EnableMethodSecurity` + `@PreAuthorize("hasRole('ADMIN')")` on
      `BookController#createBook`, so only `admin` can create books even though both users can read them.
- Demo (see curl script below): show 401 (no credentials) → 200 (user, GET) → 403 (user, POST) → 201 (admin, POST).

---

## Live demo script (run this during the interview)

With the app running (`mvn spring-boot:run -Dspring-boot.run.profiles=dev`):

```bash
# 1. No credentials -> 401 Unauthorized (authentication required)
curl -i http://localhost:8080/api/books

# 2. As 'user' -> 200 OK, list includes a live externalRating from the Feign call
curl -s -u user:user123 http://localhost:8080/api/books | jq

# 3. As 'user' trying to create a book -> 403 Forbidden (method-level @PreAuthorize requires ADMIN)
curl -i -u user:user123 -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code","genre":"Tech","price":35.0,"authorId":1}'

# 4. As 'admin' -> 201 Created
curl -s -u admin:admin123 -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code","genre":"Tech","price":35.0,"authorId":1}' | jq

# 5. Actuator health (shows circuit breaker / DB components)
curl -s http://localhost:8080/actuator/health | jq

# 6. H2 console (dev profile only) — browse seeded data visually
open http://localhost:8080/h2-console
```

## Running just the one endpoint's test pyramid one endpoint's test pyramid

```bash
mvn -Dtest=BookServiceTest,BookRepositoryTest,BookControllerTest,BookControllerIntegrationTest test
```

## A note on Lombok

This project uses **Lombok 1.18.48**, which is the first release to support JDK 27 (earlier versions fail
with `ClassNotFoundException: com.sun.tools.javac.tree.EndPosTable` because they rely on internal `javac`
APIs that changed in recent JDKs). Annotations used: `@Getter`/`@Setter`/`@Builder`/`@NoArgsConstructor`/
`@AllArgsConstructor`/`@ToString` on the entities (`Author`, `Book`), `@RequiredArgsConstructor` for
constructor injection (`BookService`, `BookController`, `NotificationController`, `DataSeeder`), and
`@Slf4j` for loggers (`RatingEnrichmentService`, `EmailNotificationService`, `SmsNotificationService`).

**Gotcha worth knowing for an interview**: `spring-cloud-starter-circuitbreaker-resilience4j` pulls in
`spring-boot-configuration-processor` using Maven's `annotationProcessor` dependency scope. The moment
*any* dependency uses that scope, `maven-compiler-plugin` stops scanning the full compile classpath for
annotation processors and builds an isolated processor path from just the `annotationProcessor`-scoped
artifacts — silently dropping Lombok (declared as `provided` scope) with no warning, just "cannot find
symbol" errors for every generated getter/setter/builder. The fix is to explicitly declare both processors
in `pom.xml`:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <annotationProcessorPaths>
            <path>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
                <version>1.18.48</version>
            </path>
            <path>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-configuration-processor</artifactId>
                <version>3.3.4</version>
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
```

If you ever see Lombok annotations being silently ignored (no compile error, just missing generated
methods) on a project that also has Spring Boot's configuration processor or any other
`annotationProcessor`-scoped dependency, this is the first thing to check.

