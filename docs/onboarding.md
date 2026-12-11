# Developer onboarding

Install Java 21, Node 24.18.0 and Docker Compose. Maven 3.9.9 is pinned by the checked-in wrapper. Windows uses mvnw.cmd; Unix uses ./mvnw (chmod +x if needed). Verify with java -version, node --version and docker info.

Run scripts/init-env.ps1 once; manually provision optional ADMIN_EMAIL/ADMIN_PASSWORD in .env (12+ characters, at most 72 UTF-8 bytes). Bootstrap inserts a new admin only; it never silently promotes an existing candidate email. To rotate credentials, use a controlled database/operator process. There is no built-in password-reset/email-verification workflow.

Backend: DATABASE_URL/DATABASE_USER/DATABASE_PASSWORD and INTERNAL_API_KEY are required. ML: INTERNAL_API_KEY; optional MODEL_PATH. Scraper: same key, BACKEND_URL and persistent SCRAPER_OUTBOX. Frontend dev: cd frontend; npm ci; npm run dev. Vite proxies /api to localhost:8080. Run each packaged Java service in a separate terminal with scripts/run-local.ps1; it copies jars outside target to avoid Windows file locks during rebuilds. For manual sessions load .env without displaying its contents.

If running on the isolated test PostgreSQL container for local demo, use a separate database forsati_local and override DATABASE_URL; tests truncate only forsati_test. Never seed normal mode with synthetic records. Source permission auditing is read-only: node scripts/audit-sources.mjs. To inspect measured code/tests/coverage: uv run python scripts/inspect-metrics.py (standard Python only, uv optional).

JavaFX: after Maven install run mvnw.cmd -pl admin-desktop javafx:run. It authenticates with backend administrator credentials, inspects jobs/sources/runs/work, triggers approved sources, and retries failed work. Network operations use JavaFX Tasks with virtual threads; controls update on the UI thread. No desktop database access exists.

Contribution discipline: review AGENTS.md, add a meaningful test for risky behavior, run relevant verification, update evidence/progress, commit descriptive changes. Do not invent team authorship or push without authorization. No paid infrastructure is required.
