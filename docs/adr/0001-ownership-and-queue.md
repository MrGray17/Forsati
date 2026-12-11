# ADR 0001 — JDBC ownership and a database-backed work queue
Status: accepted for this implementation.

PostgreSQL transactions, unique constraints and leases solve the required reliable ingestion workflow without an extra broker. Only backend-service has JDBC. Remote inference never runs within a DB transaction. This preserves recovery during ML outages and keeps deployment small. Consequence: polling throughput and current single-worker scheduling should be measured before substantially expanding ingestion volume.
