# TTT-Backend

Spring Boot backend for the TTT website. It serves the public data the frontend needs:

- **Roster** (`Aufstellung`): members, ranks, medals, campaign ribbons and Abteilungen from a PostgreSQL database.
  Members and ranks are synchronized from Authentik (Discord login federated through Authentik).
- **Events**: upcoming events for the left sidebar, read from the [Slotbot API](https://slotbot.de/backend/swagger-ui/index.html).

The frontend lives in [ttt-frontend](https://github.com/TacticalTrainingTeam/ttt-frontend).

## API

All endpoints are public, read-only and return JSON. Every other request is rejected with `403`.

| Endpoint                                | Response                                                     |
| --------------------------------------- | ------------------------------------------------------------ |
| `GET /api/v1/members`                   | `{ members: Member[], total, lastUpdated }`                  |
| `GET /api/v1/members/stats`             | `{ stats: Record<rank, number>, totalMembers, activeMembers }` |
| `GET /api/v1/events/upcoming?limit={n}` | `{ events: SlotbotEvent[] }`, `limit` 1–20, default 5        |
| `GET /actuator/health`                  | Health status (liveness/readiness probes)                    |

The response shapes match `src/app/shared/types/member.types.ts` and `events.types.ts` in ttt-frontend.
If Slotbot is unreachable, `/events/upcoming` answers `502`, and the sidebar shows its empty state.

## How it works

- **Member sync**: every 15 minutes the backend reads all active Authentik users in one of the configured rank groups.
  Name is the Authentik display name (`name`); username and other attributes are never used. Users without a name are skipped.
  The avatar is taken over only if it is an `https` URL and not Gravatar, which would expose an e-mail hash.
  Users that drop out of all rank groups are set inactive. Their medals stay in the database.
  If Authentik returns no members or fails, the current roster is kept.
- **Abteilungen** are reference data (`V2__abteilungen.sql`); each row carries its Authentik group UUID,
  and the sync assigns members by group membership.
- **Medals and campaign ribbons** are maintained in the database (SQL for now, an admin UI later).
- **Caching**: roster and Slotbot responses are cached for 5 minutes; the roster cache is cleared after each sync.
- **Schema** is managed by Flyway (`src/main/resources/db/migration`); Hibernate only validates it.

## Configuration

| Environment variable     | Purpose                                                    | Default                               |
| ------------------------ | ---------------------------------------------------------- | ------------------------------------- |
| `DATABASE_URL`           | JDBC URL of the PostgreSQL database                        | `jdbc:postgresql://localhost:5432/ttt` |
| `DATABASE_USERNAME`      | Database user                                              | `ttt`                                 |
| `DATABASE_PASSWORD`      | Database password                                          |                                       |
| `AUTHENTIK_BASE_URL`     | Authentik API base, e.g. `https://auth.example.org/api/v3` |                                       |
| `AUTHENTIK_BEARER_TOKEN` | Authentik API token with read access to users              |                                       |
| `MEMBER_SYNC_ENABLED`    | Turns the Authentik sync on or off                         | `true`                                |
| `SLOTBOT_BASE_URL`       | Slotbot API base                                           | `https://slotbot.de/backend/slotbot/api/v1` |
| `SLOTBOT_API_TOKEN`      | Slotbot API key (request one from the Slotbot maintainer)  |                                       |
| `SLOTBOT_EVENT_URL_TEMPLATE` | Link to an event page, `{id}` is replaced              | `https://events.tacticalteam.de/events/{id}` |

The Authentik group UUIDs of the six ranks are set in `application.yaml`. They are identifiers, not credentials:
the Authentik API only answers with a valid token. A deployment can override one with an environment variable,
e.g. `TTT_AUTHENTIK_RANKGROUPS_OFFIZIER=<uuid>`.
For local secrets, create `src/main/resources/local-overrides.yaml` (git-ignored).

## Development

Requires Java 25. Maven comes with the wrapper.

```bash
./mvnw verify                 # build and run all tests
./mvnw spring-boot:test-run   # start on :8080 with an empty in-memory H2 database
```

`spring-boot:test-run` starts the `local` profile: no PostgreSQL, Authentik sync off. To sync real members
into the in-memory database, set `MEMBER_SYNC_ENABLED=true`, `AUTHENTIK_BASE_URL` and `AUTHENTIK_BEARER_TOKEN`.
Events need `SLOTBOT_API_TOKEN`; without it the backend does not call Slotbot and the event list stays empty.

Tests run with the `test` profile on top: fixed test data from `src/test/resources/db/testdata` and the
Authentik sync always off, whatever the environment says.
The ttt-frontend dev server (`pnpm start`) proxies `/api` to `localhost:8080`.

In VS Code, the Java null analysis (JSpecify, every package is `@NullMarked`) reports method references on
unannotated JDK interfaces as "unchecked conversion". To hide only that category, point `java.settings.url` to a
prefs file containing `org.eclipse.jdt.core.compiler.problem.nullUncheckedConversion=ignore`.

## Deployment

```bash
docker build -t ttt-backend .
```

The image runs as a non-root user on port 8080. Route `/api` on the website domain to the backend
(e.g. a Traefik path rule), so the frontend calls it same-origin without CORS. Do not expose `/actuator`
publicly except `/actuator/health`. The security configuration denies everything else anyway.
