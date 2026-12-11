# Implementation ledger

Baseline: 2026-12-11, empty local main branch, origin https://github.com/MrGray17/Forsati.git, no remote refs. Java 21.0.12.1, Node 24.18.0, Docker Engine 29.10.1 available. Maven not installed; isolated Maven 3.9.9 downloaded from Maven Central.

## Plan and acceptance gates

1. M0: contracts, Maven reactor/wrapper, architecture, CI. Verify reactor build.
2. M1: source audits, guarded adapters, fixtures, ingestion and quality. Live collection only after authorization evidence. Target two integrations including HTML; do not misrepresent parser fixtures as live success.
3. M2: Java Unicode NLP, dictionary extraction, Weka training/evaluation and serialized model. Genuine independent labels required for reported quality.
4. M3: PostgreSQL schema, idempotent revision ingestion, fenced work queue, search and explorer. Verify real PostgreSQL integration tests.
5. M4: authentication, candidate ownership, versioned profile, PDF review, recommendation and analytics.
6. M5: favorites, in-app alerts, admin APIs/JavaFX, responsive UI.
7. M6: security, failure recovery, browser/API tests, Compose, performance and coverage evidence.
8. M7: implementation-derived UML, English report/presentation, compliance/traceability and audit.

## Initial blockers

- Requested exact filenames Mini-projet - GI.pdf and ATAA_Cahier_de_conception_FR(1).pdf not located on Desktop. Alternative ATAA_Cahier_de_conception_FR.pdf, ATAA_Team_Architecture_and_Kickoff.pdf, Cahier_des_charges_Morocco_Career_Intelligence.pdf located; extraction pending.
- No collection/redistribution authorization established yet. No genuine dataset or human-reviewed labels supplied. No performance or model quality claims permitted.

Milestones remain in progress until evidence is recorded below.

## Verified implementation / 2026-12-11

- M0 foundations delivered: Maven reactor/wrapper (3.9.9 checksum verified), Java 21 / Spring Boot 4.1.3, canonical DTOs/OpenAPI, ADRs, schema and CI. Remote was empty at inspection; no push performed.
- M1 collection framework implemented: CIH HTML and documented-schema SmartRecruiters adapters, observed CIH listing/detail selectors, source approval with expiry, bounded/retrying/rate-limited HTTP including stalled-body cancellation, persistent outbox and backend run/quarantine reporting. **Live acceptance blocked:** no source has established collection/retention/intended-use authorization. All ten candidates disabled; zero genuine retained records; no authorized live integration claimed.
- M2 Java intelligence implemented and tested: Unicode/stop words, dictionary/regex skills including punctuation, actual four-model Weka comparison, train-only TF-IDF, duplicate-component grouping, disjoint stratified partitions, serialization/version identity. **Real quality blocked:** no genuine independently reviewed labels; no production model loaded; null/unvalidated predictions. Mechanics fixtures are synthetic.
- M3 core application verified: PostgreSQL/Flyway, concurrent idempotent/revisioned ingestion, atomic enqueue, fenced/expiring leases, stale-result rejection, retry exhaustion/manual recovery, real HTTP ML outage, search/detail APIs and frontend. Actual 10,000-row synthetic search experiment recorded. Genuine-data acceptance still pending M1.
- M4 candidate flow verified: actual HTTP/browser registration, authentication, owned optimistic profile, consented PDF review through real container services and explicit confirmation, explainable compatibility, gaps and sample analytics. Experience-aware ranking and final-model evaluation remain incomplete.
- M5 useful product delivered: favorites, in-app alerts with consistent search/company semantics and serialized rule limit, admin permissions/work/runs/quality APIs, JavaFX MVC. The actual JavaFX scene was rendered/tested without opening a window. Desktop authenticated interaction beyond scene rendering remains less extensively validated.
- M6 evidence delivered: JUnit/PostgreSQL/JavaFX, desktop/mobile Playwright, lint/type/build, JaCoCo, npm audit and Java OSV scan, all five Compose services healthy, isolated pg_dump/pg_restore comparison. Jackson 2.20.1 findings corrected with 2.23.0. Broad coverage target remains unmet in scraper/desktop/contracts; no public-security or representativeness claim. Initial IPv6 localhost frontend health-probe issue corrected using 127.0.0.1. Final actual counts/timings are generated in engineering-metrics.json and final-audit.md, not copied manually here.
- M7 academic artifacts delivered: actual Mermaid diagram sources, compliance and V-model matrices, test specification/results, English seven-page report, nine-slide English presentation manuscript, demonstration/onboarding/deployment/privacy/troubleshooting and proposed individual learning guides. **PPTX export blocked:** mandatory presentation runtime loader tool is unavailable; no rendered deck claimed. Five-student usability study and real teamwork evidence must be supplied by the team.

## Specification review

Alternative local design PDFs were extracted/read. ATAA_Cahier_de_conception_FR.pdf v2.0 agrees with the career platform/PostgreSQL design. ATAA_Team_Architecture_and_Kickoff.pdf is an older procurement proposal; it was treated as stale. No exact Mini-projet - GI.pdf or ATAA_Cahier_de_conception_FR(1).pdf was found on Desktop.

Final acceptance remains **partially unmet**, chiefly authorization/genuine collection/independent labels and quality, exported presentation, remaining coverage and public deployment hardening. The final audit distinguishes the running verified engineering from those unresolved requirements.
