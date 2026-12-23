# Peer Tutoring Exchange

Spring Boot Lab 02 implementation for managing tutor profiles (`TutorProfile`) and tutoring offers (`TutoringOffer`) backed by PostgreSQL and Spring Data JPA.

## Tech Stack
- Java 21
- Spring Boot 4.1.2 (Web MVC, Data JPA, Validation)
- PostgreSQL

## Database & Setup Instructions
1. Create a PostgreSQL database:
   ```sql
   CREATE DATABASE peer_tutoring_exchange;
   ```
2. Configure connection credentials using environment variables or directly in `src/main/resources/application.properties`:
   - `DB_URL` (default: `jdbc:postgresql://localhost:5432/peer_tutoring_exchange`)
   - `DB_USERNAME` (default: `postgres`)
   - `DB_PASSWORD` (default: `postgres`)
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```
   Hibernate uses `spring.jpa.hibernate.ddl-auto=update`, so tables (`tutor_profiles`, `tutor_profile_tags`, `tutoring_offers`, `tutoring_offer_tags`) are created automatically on startup.

## DTO Decisions
- Separate DTOs exist for each operation in `edu.sst.peertutoringexchange.dto`:
  - `CreateRequest`: requires all mandatory fields (`name` and valid `email` for profiles; `title`, `description`, and `ownerId` for offers).
  - `ReplaceRequest` (`PUT`): supplies the full editable state while preserving the generated `id`.
  - `PatchRequest` (`PATCH`): all fields are optional.
  - `Response`: returned for all successful reads and writes (`id` is always included; `TutoringOfferResponse` exposes `ownerId` instead of embedding the entity).
- **Explicit `null` handling in `PATCH`:**
  - Any field that is omitted or explicitly sent as `null` in a `PATCH` request leaves the existing value unchanged.
  - Supplying a blank string (`""` or whitespace) for `name`, `email`, `title`, or `description` is rejected with `400 Bad Request`.
  - Updating one field (e.g., `bio` or `description`) preserves all other fields and the generated `id`.

## Endpoints & Examples

### Tutor Profiles (`/api/profiles`)
- `POST /api/profiles` (`201 Created`)
  ```json
  {
    "name": "Asha Rao",
    "email": "asha@example.test",
    "bio": "Teaches Java to beginners",
    "tags": ["java"]
  }
  ```
- `GET /api/profiles` (`200 OK`)
- `GET /api/profiles/{id}` (`200 OK`, `404 Not Found`)
- `PUT /api/profiles/{id}` (`200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict`)
- `PATCH /api/profiles/{id}` (`200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict`)
- `GET /api/profiles/search?tag=JAVA` (`200 OK`, case-insensitive complete tag match, `400 Bad Request` if blank)

### Tutoring Offers (`/api/listings`)
- `POST /api/listings` (`201 Created`, `400 Bad Request`, `404 Not Found` if `ownerId` does not exist)
  ```json
  {
    "title": "Java collections practice",
    "description": "Beginner exercises on lists and maps",
    "tags": ["collections"],
    "ownerId": 1
  }
  ```
- `GET /api/listings` (`200 OK`)
- `GET /api/listings/{id}` (`200 OK`, `404 Not Found`)
- `PUT /api/listings/{id}` (`200 OK`, `400 Bad Request`, `404 Not Found`)
- `PATCH /api/listings/{id}` (`200 OK`, `400 Bad Request`, `404 Not Found`)
- `GET /api/listings/search?tag=collections` (`200 OK`, case-insensitive complete tag match, `400 Bad Request` if blank)
- `GET /api/listings/by-owner/{ownerId}` (`200 OK`, `404 Not Found` if profile does not exist)

## Verification Results
- Automated controller (`@WebMvcTest`) and service unit tests pass (`mvn test`: 17 tests, 0 failures).
- Import `postman_collection.json` into Postman to run the manual verification checklist against a running PostgreSQL instance (including persistence across application restart).
