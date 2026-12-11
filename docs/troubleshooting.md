# Troubleshooting

| Symptom | Diagnosis and action |
| --- | --- |
| Port 8080 already used | Inspect listener ownership. Choose another local port/proxy or stop your own previous Forsati process. Do not kill unrelated applications. |
| Maven cannot rename executable jar on Windows | A service is running directly from target. Stop that own process; use scripts/run-local.ps1, which launches a copy. Never skip failing tests to hide a build error. |
| All lists/charts empty | Expected when no authorized corpus exists. Inspect sources/runs and permission evidence. Never add fake production jobs. |
| Source returns forbidden | Check enabled state, authorization status, dated proof and expiry, and current robots/terms. Permission uncertainty must fail closed. |
| Classifications unvalidated | MODEL_PATH is unset. Build a legitimate reviewed corpus and evaluate; extraction remains available. |
| Candidate gets 409 on save | Another profile revision exists. Reload and review before saving; do not overwrite blindly. |
| CV yields no text | Scanned or image-only PDF. Offer manual entry; OCR is not implemented. |
| CV unavailable | Check ML skill endpoint authentication/health. No CV is sent to an external model. |
| PostgreSQL tests skipped | Set TEST_DATABASE_URL and TEST_DATABASE_PASSWORD for an isolated test database. |
| Browser download fails | Bounded network retry; Chromium full binary may already be available even if headless-shell download failed. Config uses channel chromium. Do not mark tests passed without execution. |
| Playwright page errors after dependency updates | Stop/restart your own Vite process; do not mutate node_modules during browser verification. |
| Slow image pulls | Docker Compose's first build may take several minutes on this network. Track logs and distinguish timeout/download failures from code failures. |
