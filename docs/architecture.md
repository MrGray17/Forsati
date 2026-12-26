# Architecture and boundaries

The backend is the only owner of PostgreSQL and migrations. Scraper and ML have no database drivers or connection strings. React and JavaFX use HTTP. Internal calls use X-Internal-Key; user APIs use an opaque bearer token whose SHA-256 digest and expiry are stored server-side. Every candidate action derives ownership from the authenticated identity, never a submitted user ID.

The monorepo is a Maven reactor with contracts and four independently executable/client modules. Spring MVC controllers delegate to repository/application services. JobInput contains source facts; JobView contains identity, observation timestamps, current revision and a distinct Prediction. JDBC queries bind user values; analytics interpolates only an internal constant allowlist of column identifiers.

## Ingestion and recovery

JobRepository.ingest normalizes text/city, validates HTTPS links, computes SHA-256 over observation-independent facts, and checks unexpired source approval. A unique source+record identity makes retries idempotent. INSERT ON CONFLICT and a row lock serialize concurrent revisions. The same transaction creates the work item. Cross-source records are not merged on title alone.

WorkQueue.claim uses a single UPDATE with SELECT FOR UPDATE SKIP LOCKED to lease one item, increment attempts and assign a random ownership token. The worker obtains the job and performs HTTP outside any database transaction. Completion locks the job, checks revision, token, state and lease expiry, validates the prediction, and writes prediction and work state transactionally. Expired leases can be reclaimed; the fifth exhausted attempt becomes FAILED. Old revisions become SUPERSEDED. Administrators may retry only current failed work.

The scraper holds a persistent file outbox and removes a record only after successful backend acknowledgement. Duplicate delivery is safe. A crash after parsing but before spool creation can require a new collection; there is no claim of an atomic source-page checkpoint. Reports are persisted by the backend. Source permissions expire and remain fail-closed.

## Intelligence

Weka FilteredClassifier fits StringToWordVector TF-IDF exclusively on training data. Baseline, multinomial Naive Bayes, Logistic and calibrated SMO with a degree-1 kernel compete on validation macro F1. The test set is evaluated only after selection, with a separate baseline comparison. Duplicate connected components are collapsed before seeded, class-stratified splitting. The initial workflow needs five independent groups per class and two classes; tiny samples are insufficient for generalization claims.

Skill extraction uses Unicode-aware boundary regexes, normalized aliases and local required/preferred cues. Recommendations use available criteria only: 0.55 skills + 0.20 domain + 0.15 city + 0.10 opportunity type, renormalized over known comparable criteria. Environment variables SCORE_SKILLS/SCORE_DOMAIN/SCORE_CITY/SCORE_TYPE override weights. Missing criteria do not become matches or mismatches. Scores are compatibility, not hiring probability. Experience is explicitly unscored until source requirements are structured. No sensitive attributes are used. Results are recomputed on request, include profile/job/engine versions and rank all active, non-expired records before returning the top 100, so there is no stale cache. Equal scores retain newest-first ordering. This in-memory ranking is intended for the academic dataset size.

## Deliberate limitations

No Kafka/Redis/Elasticsearch, no external LLM, no scraped candidate data, no automatic production fixture import. Job descriptions must have permission for retention and display. Dark mode is supported; English translations have a foundation but not full screen coverage. JavaFX shows useful JSON inspection views rather than duplicating business logic. A public deployment still needs TLS termination, operational access controls and verified source/data permissions.

See versioned diagrams in diagrams/ and architecture decisions in adr/.
