pl# Plan: Rick and Morty API Wrapper — Spring Boot Implementation

**TL;DR:** We implement a Spring Boot REST wrapper with strict TDD approach. The project is divided into 6 phases: initial setup, DTOs/schema, WebClient with cache, error handling, and comprehensive testing. Each task follows the failing-test → implementation pattern.

---

## Phase 1: Initial Configuration & Project Structure

### Task 1.1: Create package structure and application configuration
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/config/ConfigurationTest.java` verifying that `application.yml` loads properties for `rickandmorty.api.url`
  - Expected property: `rickandmorty.api.url=https://rickandmortyapi.com/api`
  
- **Implementation:**
  - Create packages: `config`, `dto`, `service`, `controller`, `exception`, `cache`
  - Create `application.yml` with property `rickandmorty.api.url` (not hardcoded)
  - Create `@Configuration` class that exposes `WebClient.Builder` as a bean

- **Files created:**
  - `src/main/resources/application.yml`
  - `src/main/java/com/fxf/rickandmorty/config/WebClientConfig.java`

- **Acceptance Criteria:**
  - ✅ Properties loaded correctly from `application.yml`
  - ✅ `WebClient.Builder` accessible for injection in services

---

### Task 1.2: Configure in-memory cache (ConcurrentHashMap)
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/cache/CharacterCacheTest.java`
  - Verify: `put(id, character)` saves, `get(id)` retrieves
  - Verify: `get(missingId)` returns `Optional.empty()`
  - jqwik property: generate random positive IDs, cache does not throw exceptions

- **Implementation:**
  - Create `@Service` class `CharacterCache` using `ConcurrentHashMap<Integer, CharacterDto>`
  - Methods: `put(Integer id, CharacterDto character)`, `get(Integer id)`
  - Annotate with `@Component` to be a singleton in Spring

- **Files:**
  - `src/main/java/com/fxf/rickandmorty/cache/CharacterCache.java`

- **Criteria:**
  - ✅ Thread-safe cache
  - ✅ O(1) retrieval

---

## Phase 2: DTOs and Validation

### Task 2.1: Create Character DTO with validation
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/dto/CharacterDtoTest.java`
  - Verify JSON deserialization → bean (exact schema fields)
  - jqwik: generate random characters with positive `id`; negative `id` should fail validation

- **Implementation:**
  - Create `CharacterDto` in `src/main/java/com/fxf/rickandmorty/dto/CharacterDto.java`
  - Fields: `id` (@Positive), `name`, `status`, `species`, `type`, `gender`, `image`
  - Create `OriginDto` with `name`, `url` (for nesting)
  - Use `@NotNull` and `@Positive` from jakarta.validation

- **Files:**
  - `src/main/java/com/fxf/rickandmorty/dto/CharacterDto.java`
  - `src/main/java/com/fxf/rickandmorty/dto/OriginDto.java`

- **Criteria:**
  - ✅ Schema matches requirements exactly
  - ✅ `@Positive` validates positive IDs
  - ✅ Deserialization from Rick and Morty API JSON works

---

### Task 2.2: Create wrapper Response DTO
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/dto/CharacterResponseTest.java`
  - Verify JSON serialization respects only schema fields

- **Implementation:**
  - Create `CharacterResponse` containing `CharacterDto`
  - Use `@JsonInclude(NON_NULL)` to not expose empty fields

- **Files:**
  - `src/main/java/com/fxf/rickandmorty/dto/CharacterResponse.java`

- **Criteria:**
  - ✅ REST response contains exactly the schema fields

---

## Phase 3: WebClient & Cache

### Task 3.1: Create service to fetch character from Rick and Morty API
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/service/RickAndMortyClientTest.java`
  - Use `MockWebServer` to simulate `/api/character/{id}` returning valid JSON
  - Verify: client maps response → `CharacterDto`
  - Test for existing ID (200 OK)
  - jqwik: generate multiple random IDs, client handles without crashes

- **Implementation:**
  - Create `RickAndMortyClient` in `service/`
  - Method: `fetchCharacter(Integer id)` returns `Mono<CharacterDto>`
  - Use injected `WebClient.Builder` to build client
  - URL base from `application.yml` via `@Value` or `@ConfigurationProperties`
  - DO NOT hardcode `rickandmortyapi.com`

- **Files:**
  - `src/main/java/com/fxf/rickandmorty/service/RickAndMortyClient.java`

- **Criteria:**
  - ✅ HTTP GET to `/api/character/{id}` works
  - ✅ JSON → `CharacterDto` mapping is automatic
  - ✅ Does not hardcode URL

---

### Task 3.2: Create service to fetch character with cache
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/service/CharacterServiceTest.java`
  - Verify: first access → query API → save to cache
  - Verify: second access → return from cache (no HTTP call)
  - Use `MockWebServer` and `CharacterCache` spy to count invocations
  - jqwik: multiple concurrent accesses to same ID, no race conditions

- **Implementation:**
  - Create `CharacterService` in `service/`
  - Method: `getCharacter(Integer id)` returns `Mono<CharacterDto>`
  - Logic: `cache.get(id)` → if exists, return `Mono.just()`
  - If not exists: call `rickAndMortyClient.fetchCharacter(id)` → save to cache → return
  - Keep `Mono` type for reactive consistency

- **Files:**
  - `src/main/java/com/fxf/rickandmorty/service/CharacterService.java`

- **Criteria:**
  - ✅ Cache prevents second HTTP call
  - ✅ Returns same object on consecutive accesses
  - ✅ Thread-safe for concurrent accesses

---

## Phase 4: Error Handling & Exceptions

### Task 4.1: Create custom exceptions
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/exception/CharacterExceptionTest.java`
  - Verify throwing `CharacterNotFoundException` for missing ID
  - Verify throwing `ExternalApiException` for 5xx errors

- **Implementation:**
  - Create `CharacterNotFoundException extends RuntimeException`
  - Create `ExternalApiException extends RuntimeException`
  - Both in `src/main/java/com/fxf/rickandmorty/exception/`

- **Files:**
  - `src/main/java/com/fxf/rickandmorty/exception/CharacterNotFoundException.java`
  - `src/main/java/com/fxf/rickandmorty/exception/ExternalApiException.java`

- **Criteria:**
  - ✅ Exceptions are throwable and catchable

---

### Task 4.2: Implement error handling in RickAndMortyClient
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/service/RickAndMortyClientErrorTest.java`
  - MockWebServer returns 404 → client throws `CharacterNotFoundException`
  - MockWebServer returns 500 → client throws `ExternalApiException`
  - MockWebServer timeout/no response → client throws `ExternalApiException`
  - jqwik: generate multiple error codes (5xx), all map to `ExternalApiException`

- **Implementation:**
  - In `RickAndMortyClient.fetchCharacter()`:
    - Use `.onStatus(status -> status.is4xxClientError(), ...)` → throw `CharacterNotFoundException`
    - Use `.onStatus(status -> status.is5xxServerError(), ...)` → throw `ExternalApiException`
    - Use `.onStatus(status -> status.value() == 404, ...)` → specifically `CharacterNotFoundException`
    - In `.onErrorResume()` map timeout exceptions to `ExternalApiException`

- **Criteria:**
  - ✅ 404 → `CharacterNotFoundException`
  - ✅ 5xx / timeout → `ExternalApiException`

---

### Task 4.3: Create GlobalExceptionHandler for HTTP responses
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/exception/GlobalExceptionHandlerTest.java`
  - Simulate GET `/api/v1/characters/{id}` request
  - If `CharacterNotFoundException` → HTTP 404 response with custom message
  - If `ExternalApiException` → HTTP 502 response with custom message

- **Implementation:**
  - Create `@RestControllerAdvice` class `GlobalExceptionHandler`
  - `@ExceptionHandler(CharacterNotFoundException.class)` → `ResponseEntity.notFound()`
  - `@ExceptionHandler(ExternalApiException.class)` → `ResponseEntity.status(HttpStatus.BAD_GATEWAY)`
  - Return JSON with `message` and timestamp

- **Files:**
  - `src/main/java/com/fxf/rickandmorty/exception/GlobalExceptionHandler.java`
  - `src/main/java/com/fxf/rickandmorty/dto/ErrorResponse.java`

- **Criteria:**
  - ✅ 404 returns with code 404 + message
  - ✅ 5xx returns with code 502 + message

---

## Phase 5: REST Controller

### Task 5.1: Create controller for GET /api/v1/characters/{id}
- **Testing:**
  - Integration test in `src/test/java/com/fxf/rickandmorty/controller/CharacterControllerTest.java`
  - Mock `CharacterService.getCharacter()` to return valid response
  - GET `/api/v1/characters/1` → HTTP 200 + `CharacterDto` JSON
  - GET `/api/v1/characters/invalid` → HTTP 400 (validation)
  - jqwik: generate valid and invalid IDs, verify correct responses

- **Implementation:**
  - Create `@RestController` `CharacterController` in `controller/`
  - Mapping: `@GetMapping("/api/v1/characters/{id}")`
  - Parameter: `@PathVariable @Positive Integer id` (validation at controller level)
  - Return: `ResponseEntity.ok(characterService.getCharacter(id))`
  - Inject `CharacterService`

- **Files:**
  - `src/main/java/com/fxf/rickandmorty/controller/CharacterController.java`

- **Criteria:**
  - ✅ Endpoint accessible at `/api/v1/characters/{id}`
  - ✅ Validation of positive ID at controller level
  - ✅ Response JSON with correct schema

---

### Task 5.2: Create e2e test with MockWebServer
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/integration/CharacterIntegrationTest.java`
  - Start app with `@SpringBootTest`
  - Use `MockWebServer` to simulate Rick and Morty API
  - GET `/api/v1/characters/1` → cache → second call without HTTP
  - Test scenarios: 200 OK, 404 Not Found, 500 Internal Server Error

- **Criteria:**
  - ✅ End-to-end flow works
  - ✅ Cache integrated with controller

---

## Phase 6: Comprehensive Testing (Property-Based Testing)

### Task 6.1: jqwik properties for Character validation
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/properties/CharacterPropertyTest.java`
  - Generate `CharacterDto` with random IDs (1-10000)
  - Property: `id` always positive → validation does not fail
  - Property: JSON with special characters in `name` → deserialization without crashes
  - Property: null characters map to default values

- **Criteria:**
  - ✅ 100+ random executions completed successfully

---

### Task 6.2: jqwik properties for WebClient
- **Testing:**
  - Test in `src/test/java/com/fxf/rickandmorty/properties/WebClientPropertyTest.java`
  - Generate multiple random positive IDs
  - Property: for each ID, client can make request without exception (with MockWebServer)

- **Criteria:**
  - ✅ Robustness against random inputs

---

## Final File Structure

```
src/
├── main/
│   ├── java/com/fxf/rickandmorty/
│   │   ├── RickAndMortyApplication.java
│   │   ├── config/WebClientConfig.java
│   │   ├── controller/CharacterController.java
│   │   ├── dto/
│   │   │   ├── CharacterDto.java
│   │   │   ├── OriginDto.java
│   │   │   ├── CharacterResponse.java
│   │   │   └── ErrorResponse.java
│   │   ├── service/
│   │   │   ├── CharacterService.java
│   │   │   └── RickAndMortyClient.java
│   │   ├── cache/CharacterCache.java
│   │   └── exception/
│   │       ├── CharacterNotFoundException.java
│   │       ├── ExternalApiException.java
│   │       └── GlobalExceptionHandler.java
│   └── resources/application.yml
└── test/
    └── java/com/fxf/rickandmorty/
        ├── config/ConfigurationTest.java
        ├── cache/CharacterCacheTest.java
        ├── dto/CharacterDtoTest.java
        ├── dto/CharacterResponseTest.java
        ├── service/RickAndMortyClientTest.java
        ├── service/CharacterServiceTest.java
        ├── service/RickAndMortyClientErrorTest.java
        ├── exception/CharacterExceptionTest.java
        ├── exception/GlobalExceptionHandlerTest.java
        ├── controller/CharacterControllerTest.java
        ├── integration/CharacterIntegrationTest.java
        ├── properties/CharacterPropertyTest.java
        └── properties/WebClientPropertyTest.java
```

---

## Required Maven Dependencies

**Already configured in pom.xml:**
- ✅ `spring-boot-starter-webflux` (WebClient)
- ✅ `spring-boot-starter-validation` (jakarta.validation)
- ✅ `jqwik` (property-based testing)
- ✅ `mockwebserver` (simulate external API)

**Possible addition (consult first):**
- `spring-boot-starter-logging` if you need detailed logs

---

## Global Acceptance Criteria

| Phase | Criteria |
|-------|----------|
| 1 | Properties loaded, WebClient bean available, cache functional |
| 2 | DTOs validated, JSON deserialization without errors |
| 3 | Client fetches data, cache prevents duplicate requests |
| 4 | 404 → `CharacterNotFoundException`, 5xx → `ExternalApiException` |
| 5 | Endpoint `/api/v1/characters/{id}` responds correctly |
| 6 | 100+ property-based tests completed without failures |

---

## Implementation Notes

1. **Strict TDD:** Each task begins with failing test (red phase), then green with implementation
2. **EARS Syntax:** Already applied in requirements; maintain consistent nomenclature
3. **No Hardcoding URLs:** Always use `application.yml`
4. **Reactive WebClient:** Return `Mono<T>` for reactive chain consistency
5. **Thread-Safe Cache:** `ConcurrentHashMap` prevents race conditions
6. **Dual-Level Validation:** Controller validates input IDs, DTOs validate API data

---

## Ready for Plan Checklist

- ✅ Requirements in `.spec/requirements.md` validated and understood
- ✅ Workflow rules in `.spec/AGENTS.md` applied
- ✅ Plan divided into 6 phases with actionable tasks
- ✅ Each task includes: testing (test-first), implementation, acceptance criteria
- ✅ File structure defined
- ✅ Maven dependencies identified
- ✅ TDD is central pattern throughout plan
- ✅ Validation with jakarta.validation, jqwik for PBT, MockWebServer for integration tests

