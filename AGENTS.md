# Forsati engineering constraints

- Java 21; Maven modules: contracts, scraper-service, ml-service, backend-service, admin-desktop. React/TypeScript strict frontend.
- Backend exclusively owns PostgreSQL; JDBC, parameterized SQL, Flyway. Internal APIs require an environment-provided secret.
- Source policy updated by the user's explicit confirmation on 2026-12-12: public-page collection may be enabled after dated robots and applicable terms review when those rules permit extraction, without obtaining separate written permission first. Record this as operator approval, never as rights-holder permission. Keep sources with extraction/reuse prohibitions disabled; never bypass restrictions. Do not infer permission for private data or unrestricted redistribution.
- Never commit proprietary descriptions, personal data, CVs, credentials or trained models containing private data. Production starts empty; synthetic fixtures are test-only.
- Preserve unknown facts as null. Keep predictions separate from source facts. No invented metrics, labels, contributions or history.
- Durable classification: transactionally enqueue revision, lease with fencing, remote call outside transaction, conditional completion, bounded retry and recovery.
- Fit NLP vocabulary on training data only; group duplicate documents before splitting. Independent human labels are required for quality claims.
- PDF extraction proposes skills; only an explicit profile save confirms them. Never log private content.
- Verify meaningful changes with tests. Record failures and blockers honestly in docs/progress.md and docs/evidence. Do not mark unverified criteria complete.
- Do not push without explicit authorization. Do not change unrelated repositories/files.
- Definitive visual identity: Chocolate Truffle (#713600, #C05800, #FDFBD4, #38240D), replacing emerald. Instrument Serif editorial type and Manrope interface type, self-hosted OFL fonts. Central semantic design tokens, AA contrast, reduced-motion support. Preserve existing APIs/authentication and label all visual-test fixtures; never seed production for screenshots.
- Frontend acceptance requires actual desktop/laptop/tablet/mobile visual checks (1440/1024/768/390), accessible forms/dialogs/navigation and working filter/save/compare flows, with evidence and honest design audit.
