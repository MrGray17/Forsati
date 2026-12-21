# Source registry and collection evidence

Updated 2026-12-12. **25 registered sources, including all 23 user-requested entries; three operational sources supply 111 genuine retained opportunities.** Registration is distinct from an implemented connector and an enabled collection.

The user explicitly replaced the separate-written-permission prerequisite with dated public-rules review and operator approval. AUTHORIZED in the existing API/database means approved for this operator scope; it does **not** assert a written rights-holder license, unrestricted redistribution or public-deployment permission. [Operator decision](evidence/collection-decision-2026-12-12.json) · [Public-feed decisions](evidence/public-feed-decisions-2026-12-12.json). Current approval review is due **2027-01-11**, as recorded in [the operator review](evidence/operator-policy-review.json).

## Actual collection

| Source | Actual retained records | Mechanically known MA country | Method |
| --- | ---: | ---: | --- |
| cih | 40 | 40 | Java HTML, two listing pages plus public details |
| credit-maroc | 20 | 11 | Published public RSS only |
| jawb | 51 | 44 | Published public RSS only |

Total: 111 genuine records, 95 mechanically unique/valid with known MA country, 16 country-unknown records. No required-field failures, duplicate canonical URL groups or exact normalized-content duplicate groups were found. Descriptions remain in the local application database and are not committed. The report retains identities/URLs/hashes only. Availability beyond the source observation and unknown deadlines are not invented. All 111 supervised categories/scores remain null/UNVALIDATED; skill extraction does not constitute independent model validation.

[Live run evidence](evidence/source-live-verification.json) · [Mechanical data checks](evidence/collected-data-quality.json) · [Browser flows on real data](evidence/live-ui-verification.json). The initial repeat of the two RSS collections preserved 110 total records without duplicate insertion. A later manual refresh added one genuine Jawb record for 111 retained records; see [manual refresh evidence](evidence/manual-refresh.json). Temporary test/operator accounts were deleted, and the existing user account was preserved.

## Registered entries

| ID | Source | Exact registered URL | Priority | Connector / policy state | Enabled |
| --- | --- | --- | --- | --- | --- |
| alten | ALTEN / SmartRecruiters | [Open](https://www.alten.ma/rejoignez-nous/) | HIGH | BLOCKED_POLICY / RESTRICTED | false |
| anapec | ANAPEC | [Open](https://www.anapec.org/) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| attijariwafa | Attijariwafa bank | [Open](https://www.attijariwafabank.com/) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| cih | CIH Bank | [Open](https://recrutement.cihbank.ma/front-offres.html) | HIGH | READY / AUTHORIZED | true |
| capgemini | Capgemini | [Open](https://www.capgemini.com/ma-en/careers/join-us/) | HIGH | BLOCKED_POLICY / PENDING_PERMISSION | false |
| credit-maroc | Crédit du Maroc (RSS officiel) | [Open](https://creditdumaroc-career.talent-soft.com/) | HIGH | READY / AUTHORIZED | true |
| deloitte | Deloitte | [Open](https://www.deloitte.com/) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| dreamjob-stages | Dreamjob — Stages | [Open](https://www.dreamjob.ma/stage/) | VERY_HIGH | BLOCKED_POLICY / RESTRICTED | false |
| dreamjob | Dreamjob.ma | [Open](https://www.dreamjob.ma/) | VERY_HIGH | BLOCKED_POLICY / RESTRICTED | false |
| emploi-public | Emploi public | [Open](https://www.emploi-public.ma/fr/) | HIGH | TLS_REVIEW / PENDING_PERMISSION | false |
| emploi | Emploi.ma | [Open](https://www.emploi.ma/) | HIGH | BLOCKED_POLICY / RESTRICTED | false |
| jesa | JESA | [Open](https://www.jesagroup.com/) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| jawb | Jawb.ma (RSS public) | [Open](https://jawb.ma/rss) | HIGH | READY / AUTHORIZED | true |
| jobzyn | Jobzyn | [Open](https://www.jobzyn.com/) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| les-talents | LesTalents.ma | [Open](https://lestalents.ma/candidats) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| marocannonces | MarocAnnonces | [Open](https://www.marocannonces.com/) | MEDIUM | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| ocp | OCP | [Open](https://careers.ocpgroup.ma/fr) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| oracle | Oracle | [Open](https://careers.oracle.com/) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| orange | Orange Maroc | [Open](https://orange.jobs/fr/fr/afrique-moyen-orient/maroc) | HIGH | BLOCKED_POLICY / PENDING_PERMISSION | false |
| rekrute | ReKrute | [Open](https://www.rekrute.com/) | HIGH | BLOCKED_POLICY / RESTRICTED | false |
| renault | Renault Group | [Open](https://www.renaultgroup.com/) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| safran | Safran | [Open](https://www.safran-group.com/jobs) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| stage | Stage.ma | [Open](https://stage.ma/offres-stage) | VERY_HIGH | BLOCKED_POLICY / RESTRICTED | false |
| stagiaires | Stagiaires.ma | [Open](https://www.stagiaires.ma/) | VERY_HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |
| stellantis | Stellantis | [Open](https://careers.stellantis.com/) | HIGH | NOT_IMPLEMENTED / PENDING_PERMISSION | false |

No source is enabled by the Flyway registration migrations. CIH, Crédit du Maroc and Jawb were enabled separately through authenticated administration under the dated operator decision. The registry exposes readiness, priority and diagnostic notes without changing existing authentication. New installs still start with no job records and disabled sources.

## Blockers and solutions

[The 131-address catalogue](morocco-sources.md) and [CSV](morocco-sources.csv) distinguish job portals, internships, official employers, agencies, public competitions and candidate homepages. A candidate homepage or international portal is not a verified Moroccan vacancy feed. HTTP 200 and redirects are transport observations, not permissions.

- **CIH solved:** JDBC DATE contract fixed and tested; current public selectors verified; per-path robots checked in Java; rate limit, bounded bodies, outbox and backend ingestion used.
- **Crédit du Maroc solved:** the custom domain fails certificate-chain verification in this environment. The published external career RSS tenant has valid TLS and works. The employee/internal tenant is never used, and original source links remain unmodified.
- **Jawb solved:** use published RSS, not its robots-disallowed API. RSS/display documentation and terms are recorded with the limited operator scope.
- **Stage/ReKrute/ALTEN:** explicit extraction/reuse limitations. ALTEN HTML was examined as well as the API; its own terms also require prior agreement. Official partner API/feed or rights-holder agreement is the path forward, not a technical bypass.
- **Dreamjob:** both general and internship RSS endpoints return HTTP 200 while the internship HTML page returns 403. The source policy restricts reproduction to personal, private, non-commercial use with attribution/date; a shared service needs an appropriate syndication agreement. Feeds remain disabled.
- **Orange/Capgemini/Emploi.ma:** usage restrictions remain recorded. Registration does not grant reuse rights.
- **Emploi public:** canonical www URL corrected, but certificate-chain validation still fails. Java PKIX/AIA and system-CA probes did not fix it. A valid certificate chain or documented official feed is needed; TLS verification remains enabled.
- **Remaining candidates:** redirects were reviewed with HEAD only; DNS/legacy TLS, 403/429, old URLs, JavaScript rendering, exact Morocco scope and parser work remain explicitly unresolved where applicable.

## Reproduce without fabricating data

Read sources through GET /api/v1/sources. Approve only a reviewed source through the existing ADMIN API, with its evidence/date/expiry and permitted scope, then POST /api/v1/admin/sources/{id}/collect. Supported connector IDs: cih, credit-maroc, jawb and the restricted legacy alten adapter. An unsupported or unapproved entry is not a working integration. Source approval expiry is enforced independently from registration.

Java verifies public host destinations and robots before each path, with an hourly robots cache, 1.5-second minimum interval, 2 MB response bound and bounded retry. A successful empty robots file is treated as having no rules; HTTP failures and invalid HTML policies fail closed. Private CV/candidate/employee pages are excluded. RSS limits are the published feed window, not a full source snapshot: do not expire records merely because they leave a latest-items feed. Actual closing dates remain unknown when absent.
