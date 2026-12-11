# V-model traceability

| Definition / design side | Implementation | Verification / validation side |
| --- | --- | --- |
| Mission: Moroccan career intelligence with real sources | Monorepo, canonical contracts, permissions registry | Final acceptance audit; genuine data and independent evaluation currently external blockers |
| BF01 source collection and provenance | JobScraper hierarchy, SafeHttp, SourceAuthorizationPolicy, CollectionService outbox | Parser/date/authorization/SSRF fixtures; live source validation remains blocked |
| BF02 Java classification and NLP | TextProcessor, SkillExtractor, TrainingPipeline, ModelBundle | NLP boundaries and actual Weka training/loading/partition tests; independent real quality pending |
| BF03 explorer and original source | JobRepository search, JobView, Public screens | PostgreSQL search tests; browser filters/empty/error/navigation; original-link fixture inspection |
| BF04 profile/authentication | AccountService, SecurityConfig, CandidateService | Actual HTTP 401/403 tests; owned versioning; real browser registration/profile/delete |
| BF05 consented CV workflow | CvService, Candidate CV review screen | PDF/consent/scanned-PDF tests; explicit confirmation before mutation |
| BF06/BF07 explanations and skill gaps | RecommendationEngine/CandidateService | Known/unknown criterion scoring and matched/missing tests; no hiring-probability claim |
| BF08/BF12 alerts/favorites | CandidateService and owned REST routes | Isolation, idempotence, browser alert lifecycle |
| BF09 sample statistics | JobRepository analytics and Market screen | Backend-generated values, zero-data browser assertions; not representative-market validation |
| BF10 administration | SourceController, QualityController, WorkQueue, JavaFX MVC | Role tests, recovery tests, desktop compilation; deeper GUI operation evidence separately gated |
| BF11 update/expiry | Content hash/revision; deadline filters and hourly MaintenanceService | Revision/stale-result tests; mass expiry from crawl absence deliberately not implemented |
| BNF01 speed | Indexed search and Java local inference | Measured 10,000-row synthetic search; real final-model timing pending |
| BNF02/03 security/privacy | Bearer roles/ownership, hashing, upload checks, deletion | API tests, dependency scans, privacy review document; no formal legal compliance claim |
| BNF04/08 durability | Transaction + DB work leases + constraints | Rollback, concurrency, expiry/fencing and outage tests; backup/restore proof separately recorded |
| BNF05 accessibility/usability | Semantic forms, explicit labels, keyboard focus, responsive CSS | Playwright mobile/desktop; no five-student usability study performed |
| BNF06 reproducibility | Wrapper, lockfile, CI, Compose, docs | Actual build/test/startup evidence rather than a plan-only signoff |

The cycle is requirements → contract/design → implementation → unit/integration/system checks → explicit acceptance decision. Tests follow changes; failed runs are corrected and rerun. The final audit distinguishes verified gates from unresolved gates instead of assigning a fictional complete milestone.
