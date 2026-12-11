# Dataset card — no released genuine corpus

Version: uncollected. Country scope: Morocco. Languages intended: French, English, Arabic. Genuine records: 0. Distribution, collection period, missingness and independent annotation counts: unavailable. No proprietary description or candidate CV is included in Git.

All parser, load and model mechanics fixtures are explicitly synthetic. They demonstrate software behavior only. Test metadata marking a human-review workflow is a simulation inside a temporary JUnit fixture, never evidence that a human labeled a corpus.

## Annotation protocol

Collect only after source approval. Export source IDs, normalized text, revisions and permission lineage to ignored datasets/private. Assign a stable document id, category, labelOrigin=HUMAN_REVIEWED and reviewer. Have two reviewers independently label a balanced subset, adjudicate disagreements and report agreement; do not claim this occurred yet. Keep weak labels separately and exclude them from independent evaluation. Avoid storing candidate details. Review taxonomy against the actual support; merge sparse classes transparently before sealing the final test set.

Each JSONL line accepted by TrainingPipeline has id, text, category, labelOrigin and reviewer. Near-duplicate connected components (token Jaccard ≥0.85) are collapsed before seeded stratified 60/20/20-style partitioning; small integer groups can change the exact ratio. At least five independent groups per class and two classes are required. The comparison is not a guarantee of statistically reliable quality on such a small corpus. Review residual semantic duplicates manually.

Record raw export checksum, normalization version, source permission references, annotation changes and evaluation partition IDs. Never publish a dataset without permission for redistribution. Recollect or import authorized JSONL through the internal ingestion API; no fixture-mode fallback exists in normal operation.
