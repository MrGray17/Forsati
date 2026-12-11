# Forsati engineering constraints

- Java 21; Maven modules: contracts, scraper-service, ml-service, backend-service, admin-desktop. React/TypeScript strict frontend.
- Backend exclusively owns PostgreSQL; JDBC, parameterized SQL, Flyway. Internal APIs require an environment-provided secret.
- Never enable a source without dated evidence permitting automation, retention and intended use. Robots permission alone is insufficient. Never bypass restrictions.
- Never commit proprietary descriptions, personal data, CVs, credentials or trained models containing private data. Production starts empty; synthetic fixtures are test-only.
- Preserve unknown facts as null. Keep predictions separate from source facts. No invented metrics, labels, contributions or history.
- Durable classification: transactionally enqueue revision, lease with fencing, remote call outside transaction, conditional completion, bounded retry and recovery.
- Fit NLP vocabulary on training data only; group duplicate documents before splitting. Independent human labels are required for quality claims.
- PDF extraction proposes skills; only an explicit profile save confirms them. Never log private content.
- Verify meaningful changes with tests. Record failures and blockers honestly in docs/progress.md and docs/evidence. Do not mark unverified criteria complete.
- Do not push without explicit authorization. Do not change unrelated repositories/files.
