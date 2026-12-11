# Data governance
Production starts with no jobs. Private authorized snapshots belong in datasets/private (ignored). No human-reviewed corpus was supplied; model quality is unvalidated. Test fixtures are synthetic and must never enter normal production.

Annotation JSONL fields: id, text, category, labelOrigin (HUMAN_REVIEWED), reviewer. Group exact and near duplicate descriptions before splitting. Obtain at least 5 independent groups per category before training; use 60/20/20 train/validation/test. Keep final test sealed.
