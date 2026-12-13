# TTT-Backend

Spring Boot backend for the public data of the TTT website. Frontend: [ttt-frontend](https://github.com/TacticalTrainingTeam/ttt-frontend).

## API

Public and read-only. Every other request gets `403`.

| Endpoint                                 | Response                                 |
| ---------------------------------------- | ---------------------------------------- |
| `GET /api/v1/members`                    | `{ members, total, lastUpdated }`        |
| `GET /api/v1/members/stats`              | `{ stats, totalMembers, activeMembers }` |
| `GET /api/v1/events/upcoming?limit=1-20` | `{ events }`, default limit 5            |
| `GET /squadxml/squad.xml`                | Arma 3 squad.xml                         |
| `GET /squadxml_tvt/squad.xml`            | Arma 3 squad.xml with the subdued logo   |
| `GET /actuator/health`                   | Health check                             |

## Data

- **Members** are synced from Authentik every 15 minutes: rank from the rank groups, Abteilungen from the groups in `V1__init.sql`. Of the Authentik profile, the website API publishes only display name, avatar and join date.
- **Medals** come from Authentik groups (`V1__init.sql`) or, like **campaign ribbons**, are maintained in the database.
- **squad.xml** lists active Soldat to Offizier with a Steam account linked in Authentik, under their Arma 3 name or display name.
- **Funktionen** (Trainer, Missionsbauer) are prepared in `V1__init.sql` but not synced yet.
- **Events** come from the [Slotbot API](https://slotbot.de/backend/swagger-ui/index.html).

## Configuration

| Variable                     | Description                                                      | Default                                |
| ---------------------------- | ---------------------------------------------------------------- | -------------------------------------- |
| `DATABASE_URL`               | PostgreSQL JDBC URL                                              | `jdbc:postgresql://localhost:5432/ttt` |
| `DATABASE_USERNAME`          | Database user                                                    | `ttt`                                  |
| `DATABASE_PASSWORD`          | Database password                                                |                                        |
| `AUTHENTIK_BASE_URL`         | Authentik API, e.g. `https://auth.example.org/api/v3`            |                                        |
| `AUTHENTIK_BEARER_TOKEN`     | Authentik token with read access to users and source connections |                                        |
| `MEMBER_SYNC_ENABLED`        | Authentik sync and squad.xml on/off                              | `true`                                 |
| `SLOTBOT_BASE_URL`           | Slotbot API, e.g. `https://slotbot.de/backend/slotbot/api/v1`    |                                        |
| `SLOTBOT_API_TOKEN`          | Slotbot API key; without it no events are loaded                 |                                        |
| `SLOTBOT_EVENT_URL_TEMPLATE` | Event link, `{id}` is replaced                                   |                                        |

Rank group UUIDs are set in `application.yaml` and can be overridden, e.g. `TTT_AUTHENTIK_RANKGROUPS_OFFIZIER`.
Local secrets go into `src/main/resources/local-overrides.yaml` (git-ignored).

## Development

Requires Java 25.

```bash
./mvnw verify                 # build and test
./mvnw spring-boot:test-run   # run on :8080 with in-memory H2, Authentik sync off unless MEMBER_SYNC_ENABLED=true
```

## Deployment

```bash
docker build -t ttt-backend .
```

The container listens on port 8080. Route `/api`, `/squadxml` and `/squadxml_tvt` on the website domain to it; of `/actuator`, expose only `/actuator/health`.
