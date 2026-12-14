# SHAKTI – NitiGrid

Spring Boot backend + your frontend in one project.

## Run

Needs Java 17+ and Maven.

```
mvn spring-boot:run
```

Open http://localhost:8080 — the page is served from `src/main/resources/static/index.html`.

## API

| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | /api/auth/register | – | `{name, email, password}` → `{token}` (50 welcome coins) |
| POST | /api/auth/login | – | `{email, password}` → `{token}` |
| POST | /api/auth/logout | Bearer | invalidate token |
| GET | /api/me | Bearer | name, email, coins, rank |
| POST | /api/coins/earn | Bearer | +10 Vidyut Coins |
| GET | /api/stats | – | dashboard numbers (demo values) |

Send the token as `Authorization: Bearer <token>`.

## Notes / next steps

- Database is a file-based H2 in `./data` (console-free, zero setup). To move to MySQL/PostgreSQL, change the driver dependency and the three `spring.datasource.*` lines.
- `/api/stats` returns fixed demo numbers; connect it to real meter data or a table when you have it.
- `/api/coins/earn` has no limits yet. Add a daily cap or tie it to real usage data before real use.
- Login uses a simple per-user token. For production, switch to Spring Security with JWT.
