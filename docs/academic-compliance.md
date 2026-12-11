# Academic compliance matrix

Project: Forsati (formerly ATAA), fourth-year Software Engineering, ENSA Kénitra. Supervisor: Professor Aniss Moumen. This matrix maps implemented functionality; it does not imply all final acceptance gates are satisfied.

| Criterion | Implementation / practical purpose | Test evidence / presentation demonstration |
| --- | --- | --- |
| Classes and objects | JobRepository, CandidateService, SafeHttp, ModelBundle and JavaFX controller | Instantiate real services through Spring; show meaningful state and dependencies |
| Encapsulation | Private HTTP clients/model/header/queues; immutable canonical records and defensive profile lists | Profile isolation/version tests; explain no public mutable model state |
| Inheritance | AbstractJobScraper implements shared date/record creation; CIH and SmartRecruiters specialize source parsing | ScraperTest: real observed HTML structure with synthetic content and JSON schema fixture |
| Polymorphism | ScraperRegistry supplies JobScraper; CollectionService calls collect without adapter-specific business logic | Switch registry adapter; show authorization remains enforced |
| Regular expressions | SkillExtractor Unicode boundaries, C/C++/.NET, contextual requirement cues; text normalization and record identity parsing | NlpTest punctuation/substrings/contexts; BusinessTest normalization |
| File processing | PDFBox in-memory CV parsing; persistent scraper outbox; annotation JSONL and Weka serialization | PDF validation/scanned-PDF tests; training/loading round trip |
| Date/time | Source parsing, LocalDate expiry/permissions, Instant observations, leases, zoned nightly schedules | ScraperTest invalid dates, approval expiry, Retry-After; expired-lease integration test |
| Exception handling | SafeHttp bounded retry/errors; ApiErrors safe statuses; worker fail/retry; JavaFX Task failures | Actual HTTP ML-outage test, invalid prediction, security and conflict responses |
| Abstract classes | AbstractJobScraper for shared adapter behavior; JavaFX Application and JavaFX Task framework inheritance | Explain shared work versus source-specific selectors |
| Interfaces | JobScraper; framework RowMapper/Callable/Collection contracts | Adapter substitution, JDBC row mapping, concurrent ingestion test |
| Inner classes | WorkQueue.Lease, SecurityConfig.AccessFilter/Bucket; JavaFX anonymous Task | Explain fencing and local request limiting; expired owner test |
| Generic classes | Page<T>, List<JobInput>, Optional<Lease>, Maps and typed callbacks | Paginated API and compiler-checked contracts; no artificial grading-only class |
| Java Collections Framework | Source registry, ordered skill dictionary, label groups, matched/missing sets | Duplicate grouping, deterministic skill matching and recommendation tests |
| Graphical user interface | admin-desktop AdminApplication (JavaFX), AdminController and AdminModel | AdminGuiTest renders and checks the real scene/controls; evidence/javafx-admin.png inspected. Authenticated interactive desktop operation remains less extensively validated. React alone is not counted as Java GUI |
| JDBC | Backend JdbcTemplate with bound values; no JPA; migrations contain PK/FK/UNIQUE/check/index constraints | Real PostgreSQL Flyway, rollback, duplicate concurrency, injection and ownership tests |
| MVC | HTTP ApiController/SourceController/QualityController + services/repositories; JavaFX view/controller/model separated | Trace a UI action through controller to backend without desktop DB access |
| JUnit | NlpTest, ScraperTest, BusinessTest, PostgresIntegrationTest | Exact executed counts/failures/skips in evidence/engineering-metrics.json |
| Web scraping | Java Jsoup CIH parser and guarded collection framework | HTML selectors observed on the actual portal; authorization/retention remains external, so no authorized live success claimed |
| Classification and NLP | Real Weka TF-IDF + supervised comparison, model artifacts, Unicode preprocessing and skill extraction | Synthetic mechanics tests train/load actual models. Genuine independent quality remains unvalidated |

Professor rubric supplied in requirements: teamwork/communication 10 points; Java concepts 30; V-model 9; innovation, meaningful classes, LOC, records and websites also evaluated. No grade is predicted. Proposed team study ownership is in team/; actual teamwork must be demonstrated by the people involved, not inferred from generated documents or fabricated commits. Counts are regenerated with scripts/inspect-metrics.py. Formatting, synthetic load rows and candidate adapter counts must never be misrepresented as academic achievements or genuine records.
