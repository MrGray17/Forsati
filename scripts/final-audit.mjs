import { readFileSync, writeFileSync } from 'node:fs';
import { execFileSync } from 'node:child_process';

function read(path){return JSON.parse(readFileSync(path,'utf8').replace(/^\uFEFF/,''));}
function log(path){const bytes=readFileSync(path);return(bytes[0]===255&&bytes[1]===254?bytes.toString('utf16le'):bytes.toString('utf8')).replaceAll('\u001b','');}
const m=read('docs/evidence/engineering-metrics.json');
const performance=read('docs/evidence/search-performance.json');
const startup=read('docs/evidence/startup.json');
const javaScan=read('docs/evidence/java-dependency-scan.json');
const npmScan=read('.tools/npm-last-audit.json');
const testCount=m.testSuites.reduce((n,s)=>n+Number(s.tests),0);
const bad=m.testSuites.reduce((n,s)=>n+Number(s.failures)+Number(s.errors),0);
const skips=m.testSuites.reduce((n,s)=>n+Number(s.skipped),0);
const browser=log('.tools/compose-e2e.log');
const browserMatch=browser.match(/(\d+) passed \(([\d.]+)s\)/);
const e2e={checkedAt:new Date().toISOString(),framework:'Playwright 1.56.1 / Chromium',baseURL:'http://127.0.0.1:3000',passed:browserMatch?Number(browserMatch[1]):null,durationSeconds:browserMatch?Number(browserMatch[2]):null,viewports:{desktop:[1440,1000],mobile:[390,844]},realCandidateJourney:true,realPdfReview:true,publicTestsUseExplicitInterceptedResponses:true};
writeFileSync('docs/evidence/browser-tests.json',JSON.stringify(e2e,null,2));
writeFileSync('docs/evidence/npm-audit-summary.json',JSON.stringify({checkedAt:new Date().toISOString(),scope:'all npm dependencies including development tools',vulnerabilities:npmScan.metadata.vulnerabilities,dependencies:npmScan.metadata.dependencies},null,2));
let head='No commit yet';try{head=execFileSync('git',['rev-parse','HEAD'],{encoding:'utf8',stdio:['ignore','pipe','ignore']}).trim()}catch{}
const rows=m.coverage.map(c=>`| ${c.module} | ${c.linesCovered} | ${c.linesMissed} | ${c.lineCoveragePercent}% |`).join('\n');
const startupPassed=startup.services.length===5&&startup.services.every(s=>s.health==='healthy');
writeFileSync('docs/final-audit.md',`# Final engineering audit — Forsati

Measured on 2026-12-11; detailed UTC timestamps are embedded in evidence files. **This is an engineering delivery with unresolved academic acceptance gates, not a claim of full completion or production readiness.**

## 1. Architecture and implemented features

Java 21 Maven monorepo: contracts, scraper-service, ml-service, backend-service and admin-desktop; strict React/TypeScript frontend. Backend-only PostgreSQL ownership through JDBC/Flyway. Private authenticated service APIs. Source facts, revisions and predictions remain distinct. Implemented: permission-gated adapters, durable delivery outbox, idempotent transactional ingestion, leased classification queue, Weka training/loading, deterministic skills, searchable APIs/UI, source links, registration/login/revocation, versioned owned profiles, consented PDF extraction/review/confirmation, compatibility explanations/skill gaps, analytics from real database contents, favorites, in-app alerts, source/work administration and JavaFX MVC.

## 2. External data and source acceptance

**Authorized working live integrations: ${m.authorizedWorkingIntegrations}. Candidate adapters: ${m.candidateAdapters}, including one Java HTML parser. Genuine collected records: ${m.genuineCollectedRecords}. Genuine unique valid records: ${m.genuineUniqueValidRecords}.** Source/category/language distributions are empty; no invented breakdown exists. The 500–1,000-record objective is unmet.

Exact URLs, robots/terms investigation and status are in [data-sources.md](data-sources.md) and [source-policy-audit.json](evidence/source-policy-audit.json). CIH has inspected HTML structure and robots-path allowance, but no established retention/display permission. ALTEN/SmartRecruiters API is restricted for our agent. Emploi.ma remains restricted. All other candidates remain pending permission. All ten sources are disabled; only CIH and SmartRecruiters have implemented candidate adapters. No live smoke success is claimed from HTTP 200, documentation or synthetic fixtures.

## 3. Models and actual evaluation

Real Java/Weka training mechanics verified for ZeroR, NaiveBayesMultinomial, Logistic and calibrated linear SMO. Duplicate grouping and stratified partitions precede train-only TF-IDF. Model selection uses validation macro F1; final test and baseline evaluation are separate. Default deployment loads **no trained production model** and returns UNVALIDATED with null category/score.

Actual independent accuracy/precision/recall/macro F1/confusion matrix: **unavailable, insufficient genuine reviewed labels**. The ≥0.75 macro F1 target is unverified. Synthetic model mechanics results are not promoted to a Moroccan ML evaluation. Dataset/model cards and annotation instructions are supplied. A representative final-model <5-second inference measurement and real skill-extraction precision/recall remain unmet.

## 4. Tests and execution evidence

JUnit: **${testCount} tests; ${bad} failures/errors; ${skips} skipped** in the recorded suites. This includes real PostgreSQL integration, canonical date serialization, actual Weka training/loading, source/regex/normalization, concurrent idempotence, transactional rollback, HTTP ML-outage recovery, fencing/revision checks, retry exhaustion, role/ownership and deletion, PDF review, alert semantics and JavaFX scene rendering. Test counts come from Surefire XML, not hand-entered estimates.

Frontend: **2 Vitest tests**, lint and strict production build verified. Playwright: **${e2e.passed ?? 'UNVERIFIED'} checks** at desktop/mobile sizes (${e2e.durationSeconds ?? 'unavailable'} seconds in the recorded run). Candidate journeys use actual Compose PostgreSQL/backend/ML services, including consented synthetic-PDF review/confirmation and account deletion. Public zero-data/error tests explicitly intercept responses. Screenshots were visually inspected. CI definitions exist; no remote GitHub Actions run is claimed because nothing was pushed.

| Module | Covered lines | Missed lines | Actual JaCoCo line coverage |
| --- | ---: | ---: | ---: |
${rows}

All production classes in each reported module remain in the denominator. Agent instrumentation is restricted to project code to avoid instrumenting third-party Weka/native math libraries; no project business logic is hidden to raise coverage. The broad 80% target remains unmet for collection/desktop/contract modules; backend and ML values above show their actual status.

## 5. Measured code size and performance

Named Java classes: **${m.javaClassCount}**; records: **${m.javaRecordCount}**; interfaces: **${m.javaInterfaceCount}**; total named declarations: **${m.javaDeclarations}** across **${m.javaSourceFiles} production Java files**. Nonblank non-comment source lines: Java **${m.javaNonBlankNonCommentLines}**, frontend **${m.frontendNonBlankNonCommentLines}**, combined **${m.totalNonBlankApplicationSourceLines}**. This defined source metric excludes generated files, dependencies, build output, tests, SQL/config/docs and anonymous-class bytecode; it is not an inflated whole-directory line count. Reproduce with scripts/inspect-metrics.py.

Search experiment: exactly **10,000 synthetic load rows**, 5 warmups, 30 measured paginated searches. Median **${performance.searchMedianMs.toFixed(2)} ms**, p95 **${performance.searchP95Ms.toFixed(2)} ms**, max **${performance.searchMaxMs.toFixed(2)} ms**. Environment: ${performance.os}, Java ${performance.java}, ${performance.logicalProcessors} logical processors, PostgreSQL 17.7 in Docker. The single-client warmed test meets the <2-second target for this fixture; it is not a general production SLA or a genuine collected dataset.

## 6. Deployment and recovery

Compose startup: **${startupPassed?'all five services healthy':'NOT fully healthy in recorded evidence'}**. Frontend HTTP ${startup.frontendStatus}; backend ${startup.backendHealth}; CSP present ${startup.cspPresent}; production job count ${startup.activeJobCount}; enabled sources ${startup.enabledSources}. PostgreSQL, ML and scraper have no published host ports. The frontend is at http://localhost:3000 and backend at loopback:8080. Initial image/dependency downloads were slow; the final actual service state is recorded in startup.json.

Isolated pg_dump/pg_restore was executed and compared by table counts and Flyway schema version; see backup-restore.json. This verifies the synthetic test snapshot restoration, not an unperformed production disaster recovery drill. DB lease/outage/retry scenarios have integration evidence. Live source outage/history-based expiry and every Compose restart permutation are not comprehensively validated.

## 7. Security findings and remaining limitations

Implemented and tested boundaries: BCrypt hashing; digest-stored expiring opaque sessions; candidate ownership; ADMIN/INTERNAL roles; bound SQL; input/upload checks; confirmation before profile mutation; account cascades; private service networking; source host/public-address checks, redirect validation, bounded/stalled-body cancellation, retries and rate limiting; safe React text rendering and nginx security headers. No real credentials or personal CVs are committed.

npm audit: **${npmScan.metadata.vulnerabilities.total} known findings** in the final response. Java OSV: **${javaScan.components} components, ${javaScan.results.length} flagged components; ${javaScan.status}**. Earlier Jackson 2.20.1 findings were corrected by 2.23.0, rebuilt and rescanned. This is not proof that all vulnerabilities are absent. Container-image scanning and comprehensive public abuse testing remain incomplete; secret scanning is configured in CI, not claimed as a completed remote run.

Public deployment still needs TLS, operator/CNDP review under Law 09-08, retention policy, hostile-PDF resource isolation, DNS-rebinding egress controls, trusted-proxy/distributed rate-limit validation and operational monitoring. Structured tracing/alert routing, OCR, full English localization, experience-aware ranking, historical emerging-skill analysis and recommendations beyond the 100 newest active records remain limited or incomplete. No five-student usability study was performed.

## 8. Academic artifacts and unresolved deliverables

Academic compliance/V-model matrices, actual Mermaid class/sequence/component/deployment/ER/use-case sources, test specification/evidence, README/onboarding/deployment/troubleshooting, source/data/model cards, demonstration guide and proposed individual learning guides are supplied. The English report is seven pages and visually inspected; presentation source contains nine slides.

**PPTX export/rendering remains blocked.** The session's [Presentations SKILL.md](C:/Users/vPro/.codex/plugins/cache/openai-primary-runtime/presentations/26.826.12353/skills/presentations/SKILL.md) states: “Call load_workspace_dependencies before running presentation builders or helper scripts.” That tool/runtime is absent. The source manuscript is provided; no exported/verified PowerPoint is claimed. Team study guides are proposals, not fabricated contributions.

Exact requested professor PDF filenames were not found. Alternative design PDFs were read; the current career-platform design and supplied requirements were implemented, while the legacy procurement kickoff was treated as stale. Test and source permissions gates remain explicit despite a running application.

## 9. Startup and demonstration commands

PowerShell, repository root:

~~~powershell
.\\scripts\\init-env.ps1  # only when .env does not already exist
docker compose up --build -d
docker compose ps
# Open http://localhost:3000
~~~

Optional administrator: set ADMIN_EMAIL/ADMIN_PASSWORD in ignored .env before first startup and recreate backend. JavaFX after Maven install: .\\mvnw.cmd -pl admin-desktop javafx:run. Follow [demo.md](demo.md). Do not activate sources without rights-holder evidence, do not import test fixtures into normal mode, and do not present synthetic Weka/load tests as real-data success.

## 10. Git audit

Code snapshot when this audit was generated: **${head}**. Descriptive local commits are allowed; **no push performed**. The final delivery message reports the final commit and working tree status after committing this audit. Reproduce with git log -1 --oneline and git status --short. No team contribution history was invented.
`);
writeFileSync('docs/test-execution.md',`# Recorded execution\n\n- Java 21 / Maven wrapper: ${testCount} tests, ${bad} failures/errors, ${skips} skipped. RUN_GUI_TESTS=1; real isolated PostgreSQL through TEST_DATABASE_URL.\n- React/TypeScript: lint and production build pass; 2 Vitest tests pass.\n- Playwright on Compose: ${e2e.passed} checks pass, desktop 1440×1000/mobile 390×844; real candidate/CV journey and explicit intercepted public-data scenarios.\n- JavaFX: actual scene rendered to evidence/javafx-admin.png without showing a window; controls and dimensions verified.\n- Search: 10,000 explicitly synthetic rows, 30 measured queries; actual environment and timing in search-performance.json.\n- Backup restore: isolated test dump restored; counts and schema version compared.\n- Source live validation and independent ML quality: not performed, permissions/labels unavailable.\n\nSee final-audit.md for exact limitations and engineering-metrics.json for per-suite and coverage results.\n`);
console.log(`Audit generated from ${testCount} tests, ${bad} errors, ${e2e.passed} browser checks; startup ${startupPassed}.`);
if(bad||skips||!startupPassed||e2e.passed!==8)process.exitCode=1;
