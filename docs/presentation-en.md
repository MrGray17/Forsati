# Forsati — English presentation manuscript

Nine slides. This is version-controlled presentation source, not a claim that a rendered PowerPoint deck was verified. The presentation skill requires a load_workspace_dependencies runtime tool for export; that tool is unavailable in this session, so PPTX export/rendering is an explicit remaining deliverable.

---

## 1. Forsati: career decisions grounded in evidence

Moroccan career intelligence · Java engineering mini-project · ENSA Kénitra · 2026–2027

El Yazid Hammoubel · Chaimae Chabab · Hasna Hani · Rokaya Lachhab

Supervisor: Professor Aniss Moumen

---

## 2. Fragmented opportunities need a trustworthy data path

- Recruitment information differs across employers and portals.
- Missing fields, duplicates and outdated records complicate comparison.
- Forsati connects source evidence, skills and transparent candidate preferences.
- The collected sample must never be presented as the whole Moroccan labor market.

---

## 3. The backend owns data and durable orchestration

- Java scraper → normalized contract → JDBC backend → PostgreSQL.
- DB-backed work items coordinate the private Java intelligence service.
- React and JavaFX consume authenticated APIs.
- Facts, predictions and model provenance stay distinct.

Speaker visual: docs/diagrams/components.mmd.

---

## 4. A source must be authorized before it becomes data

- CIH HTML structure was inspected and its Java parser tested.
- SmartRecruiters has an implemented documented-schema candidate adapter.
- API robots restrictions and uncertain reuse rights keep sources disabled.
- Current genuine retained records and authorized live integrations: zero.

Sources: docs/data-sources.md and evidence/source-policy-audit.json, checked 2026-12-11.

---

## 5. Real Java ML is implemented; quality remains unvalidated

- Unicode preprocessing and training-only TF-IDF.
- Baseline, Naive Bayes, Logistic and linear SMO comparison.
- Duplicate grouping, stratified partitions and validation macro F1 selection.
- Real model serialization/loading tests use explicit synthetic fixtures.
- Independent human-reviewed Moroccan labels are still required.

---

## 6. Transactions and fencing protect recovery

- Store job and classification work in one transaction.
- Claim with an expiry and a unique ownership token.
- Perform inference outside the database transaction.
- Reject stale owners and revisions; bound retries and permit controlled recovery.

Speaker visual: docs/diagrams/classification-sequence.mmd.

---

## 7. Candidates control their profile and understand compatibility

- Consent before PDF extraction; review and confirmation before saving.
- Known skill/domain/city/type criteria produce explainable compatibility.
- Unknown criteria remain unevaluated; scores are not hiring probabilities.
- Owned favorites, in-app alerts and account deletion support practical use.

---

## 8. Evidence includes failures and measured limits

- Show latest JUnit counts and JaCoCo percentages from engineering-metrics.json.
- Show actual desktop/mobile browser journey results and screenshots.
- Show median/p95/max search latency on the labeled 10,000-row load fixture.
- Show source permission audit and dependency scan outcomes.
- Do not substitute synthetic test metrics for real model quality.

---

## 9. The next acceptance gate is genuine, reviewed data

Obtain source permission → collect and audit real records → independently annotate → evaluate the selected model → revalidate deployment and remaining security/coverage gaps.

The engineering path is executable and testable. Academic acceptance depends on the evidence and unresolved gates, not on a claim of completeness.
