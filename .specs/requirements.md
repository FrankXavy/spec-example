# Requirements - Rick and Morty API Wrapper

## 1. Context & Ubiquitous Requirements
- **Goal:** Provide a simplified REST API to consume character data from the Rick and Morty API.
- **Ubiquitous:** The system shall use Spring WebClient for all external communication.
- **Ubiquitous:** All endpoints shall be prefixed with `/api/v1`.

## 2. Functional Requirements (EARS Syntax)

### Character Schema
- **Ubiquitous:** The character response payload shall strictly contain exactly these fields:
    - `id`: Integer
    - `name`: String
    - `status`: String
    - `species`: String
    - `type`: String
    - `gender`: String
    - `origin`: Object containing `name` (String) and `url` (String)
    - `image`: String

### Retrieval & Caching
- **Event-driven:** When a user requests a character via `GET /api/v1/characters/{id}`, the system shall look it up in the In-Memory cache first.
- **State-driven:** While querying, if the item is not in the cache, the system shall fetch it from `https://rickandmortyapi.com/api/character/{id}` and cache it.
- **State-driven:** If the external API returns a "404 Not Found", the system shall return a custom 404 error message indicating the character does not exist.
- **Unwanted Behavior:** If the external API returns a 5xx error or is unreachable, the system shall return a 502 Bad Gateway status.

### Constraints
- **State-driven:** While listing or filtering characters, the system shall NOT support pagination. Only individual target ID retrievals are required.

## 3. Technical Constraints & Patterns
- **Validation:** Use `jakarta.validation` to ensure input IDs are positive integers.
- **Testing:**
    - **PBT (Property-Based Testing):** Use **jqwik** to validate that edge-case IDs and random string payloads from the external API mapping do not cause server crashes.
    - **Integration:** Use **MockWebServer** to simulate the external API responses without hitting the internet.
