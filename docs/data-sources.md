# Source authorization registry

Audit date: 2026-12-11. Machine-readable policy evidence: evidence/source-policy-audit.json. All entries below are disabled. No written source permission was supplied or found establishing all of collection, retention and intended redistribution. Jobs/labels have not been fabricated to bypass this gate.

| ID | Exact candidate URL | Investigation and current decision |
| --- | --- | --- |
| cih | https://recrutement.cihbank.ma/front-offres.html | Public HTML inspected; h3.offreLink links, tr location cells, small dd-MM-yyyy date/contract; detail .offer-detail verified. Robots explicitly allows these listing/detail paths. Retention/display terms not established: PENDING_PERMISSION. HTML adapter fixture tests only. |
| alten | https://jobs.smartrecruiters.com/ALTEN | Redirects to https://careers.smartrecruiters.com/ALTEN. Official Posting API documented at https://developers.smartrecruiters.com/docs/endpoints. https://api.smartrecruiters.com/robots.txt disallows all agents except its specific LinkedInBot allowance. Forsati is not LinkedInBot. RESTRICTED; no live API collection. JSON adapter follows documented schema, not a verified authorized integration. |
| capgemini | https://www.capgemini.com/ma-en/careers/join-us/ | Current page and https://www.capgemini.com/terms-of-use/ examined. No license for intended aggregation established. PENDING_PERMISSION; adapter not implemented. |
| ocp | https://careers.ocpgroup.ma/fr | Current page points to ocpgroup.wd103.myworkdayjobs.com for applications. Workday collection/retention permission not established. PENDING_PERMISSION; adapter not implemented. |
| orange | https://orange.jobs/fr/fr/afrique-moyen-orient/maroc | Current Morocco career page inspected. No permission established. PENDING_PERMISSION; adapter not implemented. |
| stage | https://stage.ma/offres-stage | Policy endpoint audited; automated aggregation license not established. PENDING_PERMISSION; adapter not implemented. |
| stagiaires | https://www.stagiaires.ma/ | Current page largely script/iframe rendered in text inspection. Policy endpoint audited; no authorized API/license established. PENDING_PERMISSION. |
| rekrute | https://www.rekrute.com/ | Current recruitment site inspected. No source permission established. PENDING_PERMISSION; no collection. |
| emploi | https://www.emploi.ma/ | Known restrictions on automated robots in the project requirements. RESTRICTED; no scraper implemented or enabled. |
| emploi-public | https://emploi-public.ma/ | Browser research could not access candidate URL; bounded policy audit records actual HTTP/network outcome. PENDING_PERMISSION. |

Robots responses and exact HTTP statuses are in the audit JSON; an unreachable policy is not permission. Some terms and job feed locations remain unverified. Do not describe the registry as ten integrated websites.

## To enable responsibly

Obtain permission from the rights holder for automation, retention, permitted fields, display/redistribution, frequency and duration. Store the evidence reference and verification date through the administrator API, with an expiration. Observe current robots rules; if permission explicitly grants an exception, retain that proof. Set a contactable SCRAPER_USER_AGENT. Run a two-page bounded smoke collection, inspect genuine parsed records, deduplication, dates/locations, and persist its run report. Only then update working-integration counts. Never send private candidate data to a source.

The current target is 500–1,000 genuine unique Moroccan listings. Current collected/valid/unique counts are all **0**; source/category/language distributions are empty, not estimated. There is no retained real snapshot suitable for offline demonstration yet.
