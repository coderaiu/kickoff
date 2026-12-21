# KickOff — Pickup Football Organizer (MVP)

**GitHub Repository:** https://github.com/coderaiu/kickoff

## Domain Description
KickOff replaces messy group chats for organizing local pickup football games (3v3, 5v5, and larger sessions).
- **Customer UI (Client Flow):** Browse upcoming and completed games filtered by pitch or status, inspect full rosters and waitlist order, join open spots (automatically entering a FIFO waitlist when full), leave games (automatically promoting the earliest waitlisted player), and view the player leaderboard sorted by rating, goals, games played, squad number, or name and grouped by position.
- **Admin Panel (Management Flow):** Live SQL aggregate dashboard (`COUNT`, `SUM`, `AVG`, `MIN`, `MAX`), game creation/editing/cancellation/deletion, payment status toggles (`PAID`/`UNPAID`), match finalization with automatic `rating_tier` updates (`GOLD >= 8.0`, `SILVER >= 7.0`, `BRONZE < 7.0` or no completed matches), and CRUD for pitches and players.

## Tech Stack & Architecture
- **Java 21**, **Spring Boot 3.5.16**, **Maven**
- **Pure Thymeleaf MVC** with offline CSS (`src/main/resources/static/css/style.css`, no external CDN)
- **`JdbcTemplate`** with **`spring-boot-starter-jdbc`** (avoids Spring Data JDBC's `"Found 0 JDBC repository interfaces."` warning)
- **In-memory H2 Database** initialized via `schema.sql` and `data.sql` (`spring.sql.init.mode=always`)
- **Strict Constructor Injection** (`final` fields, zero `@Autowired` field injection in `src/main/java`)
- **OOP & Patterns:**
  - `abstract class Person` extended by `Player` and `Organizer`
  - Interfaces `Payable`, `Manageable`, `Comparable<Player>`
  - Composition (`Game` owns `ScoreSummary`), Aggregation (`Game` holds `Player` roster), Association (`Game` references `Pitch` and `Organizer`), Dependency (`Organizer.finalizeMatch(MatchReport)`)
  - Repository Pattern (5 interfaces + `Jdbc*Repository` implementations)
  - Strategy Pattern (`RatingTierStrategy` / `StandardRatingTierStrategy` and `PlayerComparators`)
  - JCF: FIFO `Queue<GameRegistration>` (`LinkedList` + `poll()`) for waitlist promotion, `LinkedHashMap` for grouping games by status and players by position
  - Custom exceptions inside `@Service` + `GlobalExceptionHandler` (`@ControllerAdvice`)

## Build & Run Instructions
```bash
mvn test
mvn spring-boot:run
```
Notes:
- If Maven Wrapper is configured in your clone, you can also run `./mvnw spring-boot:run`.
- In IntelliJ IDEA, open `pom.xml` as a Maven project, click **Reload All Maven Projects**, run `GameServiceTest`, and start `KickoffApplication`.

## H2 Console
- **URL:** `http://localhost:8080/h2-console`
- **JDBC URL:** `jdbc:h2:mem:kickoffDB`
- **User Name:** `sa`
- **Password:** *(blank)*

## Endpoints
### Customer UI (`CustomerWebController`)
- `GET /` (optional filters: `?pitchId=&status=`)
- `GET /games/{id}`
- `POST /games/{id}/join`
- `POST /games/{id}/leave` (FIFO waitlist promotion)
- `GET /leaderboard` (`?sort=rating|goals|games|squad|name&position=ALL|GK|DEF|MID|FWD`)

### Admin Panel (`AdminWebController`)
- `GET /admin`
- `GET /admin/games/new`, `POST /admin/games`
- `GET /admin/games/{id}/edit`, `POST /admin/games/{id}/edit`
- `GET /admin/games/{id}/manage`
- `POST /admin/games/{gameId}/registrations/{regId}/toggle-paid`
- `POST /admin/games/{id}/finalize`
- `POST /admin/games/{id}/cancel`
- `POST /admin/games/{id}/delete`
- `GET /admin/pitches`, `POST /admin/pitches`, `GET /admin/pitches/{id}/edit`, `POST /admin/pitches/{id}/edit`, `POST /admin/pitches/{id}/delete`
- `GET /admin/players`, `POST /admin/players`, `GET /admin/players/{id}/edit`, `POST /admin/players/{id}/edit`, `POST /admin/players/{id}/delete`

## Database Integrity & Business Rules
- **Restrictive player FK:** `fk_reg_player` does NOT use `ON DELETE CASCADE`; deleting players with existing registrations or deleting `COMPLETED` games is blocked in `@Service`. Deleting a pitch with games is also blocked.
- **Unique & check constraints:** `UNIQUE (squad_number)` on `players`, `UNIQUE (game_id, player_id)` on `game_registrations`, `team_a_score >= 0`, `team_b_score >= 0`, `chk_completed_scores`, and `chk_unplayed_scores`.
- **Exact money precision:** `DECIMAL(10,2)` columns mapped to `BigDecimal` (scale `2`, `HALF_UP`).
- **Revenue exclusion rule:** Games with `status = 'CANCELLED'` are explicitly excluded from `expectedRevenue`, `collectedRevenue`, and `MIN`/`MAX` fee stats in `AdminStatsService`. All aggregates use `COALESCE`.
- **Capacity & waitlist rules:** `max_players <= pitch.capacity` and `max_players >= currentJoinedCount` are enforced in `GameService`. Raising `max_players` on a full game promotes queued `WAITLIST` players in FIFO order.
- **Null-safe entity equality:** `Person`, `Pitch`, `Game`, and `GameRegistration` compare persisted IDs (`id != null && id > 0`), so unsaved entities never collide in collections.

## Seeded Startup Metrics (`data.sql`)
- Games: `OPEN = 2`, `FULL = 1` (`Friday Night 3v3`), `COMPLETED = 1` (`Midweek Indoor Derby`, 5–3)
- Total goals: `8` | Average match rating: `7.75`
- Expected revenue: `6100.00 KGS` | Collected revenue: `4200.00 KGS`

## Express Refactoring Hotspots
- `src/main/java/com/example/kickoff/service/GameService.java`
- `src/main/java/com/example/kickoff/service/StandardRatingTierStrategy.java`
- `src/main/java/com/example/kickoff/model/PlayerComparators.java`
