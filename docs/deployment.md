# Deployment, backup and recovery

For the user's chosen hosting on this Windows PC, use [the public tunnel guide](public-from-pc.md). Publier-Forsati.cmd starts a temporary HTTPS Cloudflare link; Arreter-Partage.cmd stops public sharing without stopping local services or deleting data. Public verification is recorded in [public-site.json](evidence/public-site.json). This temporary sharing mode does not claim permanent production hosting.

Start: scripts/init-env.ps1; docker compose up --build -d. Check docker compose ps and docker compose logs --tail 100 backend. Health endpoints expose health only publicly; detailed internal administration requires authorization. Scraper runs nightly at 04:00 Africa/Casablanca only for enabled sources, and retries its delivery outbox every 30 seconds. Classification polling runs every two seconds; lease duration 45 seconds; request timeout 20 seconds; five attempts maximum. No model is required to start; extraction still works and classification is explicitly UNVALIDATED.

Set ADMIN_EMAIL and ADMIN_PASSWORD before first start if admin functions are needed. Do not expose postgres/ml/scraper ports, INTERNAL_API_KEY or actuator internals. Production requires TLS, reviewed permissions/privacy procedures, dependency and container scans, limits/monitoring and a backup policy. First Compose builds need Internet access to Maven Central/npm/container registries. Review evidence/startup.json for actual verification status; do not infer a successful clean startup merely from Compose syntax validation.

## PostgreSQL backup

PowerShell should use pg_dump's file output inside the container, then docker compose cp, avoiding PowerShell 5 binary-redirection corruption:

~~~powershell
docker compose exec -T postgres pg_dump -U forsati -d forsati -Fc -f /tmp/forsati-backup.dump
New-Item -ItemType Directory -Force backups
docker compose cp postgres:/tmp/forsati-backup.dump backups/forsati-backup.dump
~~~

Backups may contain personal data: keep backups outside Git, encrypted, access controlled, with an approved retention period. Restore into a new isolated database first:

~~~powershell
docker compose cp backups/forsati-backup.dump postgres:/tmp/forsati-backup.dump
docker compose exec -T postgres createdb -U forsati forsati_restore
docker compose exec -T postgres pg_restore -U forsati -d forsati_restore --no-owner /tmp/forsati-backup.dump
~~~

Validate row counts and schema before redirecting the backend. Never overwrite the live database as a routine restore test. Evidence of a tested restore is recorded separately; instructions alone are not proof of recovery.

## Failure recovery

ML down: jobs remain searchable; work retries with bounded exponential backoff. Crashed worker: lease expires and another claim gets a new fencing token. Revision changed: old result cannot update the current job. Fifth attempt crashed: expired exhausted lease becomes FAILED. Admin retry resets only current failed work. Source revoked/expired: new collection and ingestion stop; already retained records require a separate rights/retention review. Scraper backend outage: records remain in persistent outbox and are resent, relying on idempotent ingestion. Missing source content never causes mass expiry after an incomplete run.
