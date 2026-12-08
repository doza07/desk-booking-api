# Desk Booking API

REST API for booking desks in a coworking space. The main goal of the project is **reliable prevention of double bookings**, including under concurrent requests.

## Features

- Create and list desks
- Book a desk for a time interval `[start, end)`
- List bookings of a desk, ordered by start time
- Overlapping bookings for the same desk are rejected with `409 Conflict`
- Back-to-back bookings (one ends exactly when the next starts) are allowed
- Consistent error format (RFC 9457 `application/problem+json`) with field-level validation errors

## Tech stack

- Java 21, Spring Boot 4.2
- Spring Web MVC, Spring Data JPA (Hibernate), Bean Validation
- PostgreSQL 19, Flyway migrations
- JUnit 6, Mockito, Testcontainers
- Docker Compose

## How double bookings are prevented

A check like "is the slot free?" followed by "save" is a classic check-then-act race: two parallel requests can both pass the check and both insert. The project protects against it on two levels:

1. **Pessimistic lock on the desk row.** `BookingService.create` runs in a transaction and first loads the desk with `SELECT ... FOR UPDATE`. Bookings for the same desk are therefore processed one by one, and the second request sees the booking committed by the first one. Bookings for different desks do not block each other. The lock lives in the database, so it works with several application instances.
2. **Exclusion constraint in PostgreSQL** as the final guarantee, in case something writes to the database bypassing the service:

   ```sql
   alter table booking
       add constraint booking_no_overlap
       exclude using gist (
           desk_id with =,
           tstzrange(start_time, end_time, '[)') with &&
       );
   ```

   A violation (SQLState `23P01`) is translated to `409 Conflict`.

A concurrency test (`BookingConcurrencyTest`) starts 10 threads that try to book the same slot at the same moment and asserts that exactly one succeeds.

## Running locally

Requirements: JDK 21, Docker.

1. Create a `.env` file in the project root (see `.env.example`):

   ```
   POSTGRES_USER=book
   POSTGRES_PASSWORD=change_me
   POSTGRES_DB=book
   ```

2. Start the database:

   ```
   docker compose up -d db
   ```

3. Start the application:

   ```
   ./mvnw spring-boot:run
   ```

   Flyway applies the migrations on startup. The API is available at `http://localhost:8080`.

## Running tests

```
./mvnw test
```

Docker must be running: integration tests start a PostgreSQL container with Testcontainers.

## API

| Method | Path | Description |
|---|---|---|
| `POST` | `/desks` | Create a desk |
| `GET` | `/desks` | List desks |
| `POST` | `/bookings` | Create a booking |
| `GET` | `/bookings?deskId={id}` | List bookings of a desk |

### Examples

Create a desk:

```
curl -X POST localhost:8080/desks \
  -H 'Content-Type: application/json' \
  -d '{"name":"A1"}'
```

Book it:

```
curl -X POST localhost:8080/bookings \
  -H 'Content-Type: application/json' \
  -d '{"deskId":1,"userName":"alice","start":"2026-12-10T10:00:00Z","end":"2026-12-10T12:00:00Z"}'
```

Booking the same slot again returns `409`:

```json
{"detail":"Time slot is already booked","status":409,"title":"Conflict"}
```

Invalid input returns `400` with the failing fields:

```json
{"detail":"Validation failed","status":400,"title":"Bad Request","errors":{"userName":"must not be blank"}}
```

### Status codes

| Code | When |
|---|---|
| `201` | Desk or booking created |
| `400` | Validation failed |
| `404` | Desk not found |
| `409` | Time slot already booked, or desk name already exists |

## Project structure

```
src/main/java/com/doza/deskbooking
├── api          controllers, request/response DTOs, exception handler
├── domain       JPA entities (Desk, Booking)
├── repository   Spring Data repositories
├── service      business logic
└── exception    domain exceptions
src/main/resources/db/migration   Flyway migrations
```

## Design decisions

- Entities are never exposed through the API; DTOs are used for requests and responses.
- The schema is owned by Flyway; Hibernate only validates it (`ddl-auto=validate`).
- Time is stored as `timestamptz` and handled as `Instant` (UTC).
- Secrets are read from environment variables and `.env`; nothing sensitive is committed.
- Domain exceptions are mapped to HTTP statuses in one place (`@RestControllerAdvice`).

## Possible next steps

- Authentication and per-user bookings
- Cancelling and updating bookings
- Pagination and filtering by date range
- CI pipeline (build, tests, image scan)