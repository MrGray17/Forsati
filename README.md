# Forsati

Career intelligence for Morocco · ENSA Kénitra · 2026–2027

Java 21 / Spring Boot 4.1.3 / JDBC / PostgreSQL 17 / Weka / Jsoup / JavaFX / React / TypeScript.

**Engineering delivery with explicit remaining acceptance gates.** The application starts empty: no authorized retained job corpus or independently reviewed labels were supplied. Two candidate adapters are implemented and tested with synthetic fixtures; **zero live integrations are currently authorized**. No real model accuracy or Moroccan market representativeness is claimed. Read [the final audit](docs/final-audit.md), [progress](docs/progress.md), and [source permissions](docs/data-sources.md).

## Start the development/demo environment

Requires Docker Compose v2, Internet for the first image/dependency download, approximately 6 GB available memory.

Windows PowerShell, from the repository root:

~~~powershell
.\scripts\init-env.ps1
# Optional: set ADMIN_EMAIL and a unique ADMIN_PASSWORD in the ignored .env before first startup.
docker compose up --build -d
docker compose ps
~~~

Open http://localhost:3000. Backend: http://localhost:8080. Internal services and PostgreSQL have no host port mappings. Secrets are generated locally; do not paste them into logs or Git. If .env already exists, keep it; the initializer deliberately refuses to overwrite it. Stop with docker compose down (volumes retained).

## Verify

~~~powershell
docker run -d --name forsati-test-db -e POSTGRES_DB=forsati_test -e POSTGRES_USER=forsati -e POSTGRES_PASSWORD=local-test-only-password -p 127.0.0.1:55432:5432 postgres:17.7-alpine
$env:TEST_DATABASE_URL='jdbc:postgresql://localhost:55432/forsati_test'
$env:TEST_DATABASE_PASSWORD='local-test-only-password'
.\mvnw.cmd -B -ntp verify
cd frontend
npm ci
npm run lint
npm run build
npm test
npx playwright install chromium --no-shell
npm run e2e
~~~

If the test container already exists, use docker start forsati-test-db. Never point TEST_DATABASE_URL at a real business database: integration tests truncate their isolated tables. Without TEST_DATABASE_URL, PostgreSQL tests are explicitly skipped; unit tests still run. Full browser journeys require an isolated running backend: set E2E_REAL_BACKEND=1. Browser public tests use explicit intercepted test responses; candidate tests with that flag use the actual HTTP API and database.

Linux/macOS: use ./mvnw and shell environment syntax. JavaFX administration after ./mvnw install: ./mvnw -pl admin-desktop javafx:run; set FORSATI_BACKEND_URL if necessary. Log in with a bootstrap administrator account. See [onboarding](docs/onboarding.md).

## Repository

| Module | Responsibility |
| --- | --- |
| contracts | Versioned source facts, predictions, generic paginated responses |
| scraper-service | Permission-gated adapters, safe HTTP, local durable delivery outbox |
| ml-service | Unicode text processing, skill extraction, real Weka training and inference |
| backend-service | Exclusive database ownership, ingestion/work leases, candidates and APIs |
| frontend | French-first responsive web interface, configurable localization foundation |
| admin-desktop | JavaFX MVC administration over authenticated HTTP |

Explore [architecture](docs/architecture.md), [API contract](contracts/openapi.json), [academic mapping](docs/academic-compliance.md), [test specification](docs/test-specification.md), [demo](docs/demo.md), and [security](docs/security-privacy.md).

Team: El Yazid Hammoubel, Chaimae Chabab, Hasna Hani, Rokaya Lachhab. Supervised by Professor Aniss Moumen. Implementation was assisted by Codex; no team contributions or collaboration history are fabricated. No GitHub push is performed without explicit permission.
