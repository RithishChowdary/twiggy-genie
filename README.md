# Twiggy Genie

Twiggy Genie is an authenticated food-ordering platform with a Spring Boot API, React frontend,
Spring AI Gemini integration, and a Spring AI MCP server.

## Run locally

Backend:

```powershell
$env:DB_USERNAME="<mysql-user>"
$env:DB_PASSWORD="<mysql-password>"
$env:JWT_SECRET="<at-least-32-byte-secret>"
$env:GOOGLE_API_KEY="<gemini-api-key>"
.\mvnw.cmd spring-boot:run
```

Frontend:

```powershell
cd frontend
npm install
npm run dev
```

Default URLs:

- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8080`
- MCP: `POST http://localhost:8080/mcp`
- Health: `http://localhost:8080/actuator/health`

## Database

The development datasource is `twiggy_genie`. The test profile uses only `twiggy_genie_test`.
Never run tests against development credentials or destructive test cleanup against `twiggy_genie`.

Apply repository migrations explicitly before deployment. `schema-migrations/` contains
targeted DDL changes; it is not a destructive or automatic reset mechanism.
Apply `20261224_user_profile_allergens_primary_key.sql` explicitly to databases that
contain the legacy `user_profile_allergens` collection table. The migration retains
the legacy table as `user_profile_allergens_legacy`, copies de-duplicated valid rows,
and creates the keyed application table. Do not use Hibernate `ddl-auto=update` for
this migration; production configuration uses `ddl-auto=validate`.

## Docker Compose

Docker Desktop's Linux engine must be running. Copy `.env.example` to `.env`, set real values,
and start the prepared stack:

```powershell
Copy-Item .env.example .env
# Edit .env, then:
docker compose up --build
```

Compose starts MySQL, the backend and nginx frontend. The backend uses the Compose network's
`mysql:3306` datasource; do not point the Compose backend at host `localhost`. Do not use
`docker compose down -v` unless deleting the named Twiggy MySQL volume is intentional.

## Tests

```powershell
.\mvnw.cmd clean test
cd frontend
npm run build
```

The backend test profile disables scheduled simulator work and real Gemini calls unless a test
explicitly supplies a mock/model.

## Environment variables

- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `GOOGLE_API_KEY` (or legacy `GEMINI_API_KEY` fallback)

Do not commit secrets or put API keys in source, logs, screenshots, or repository files.
