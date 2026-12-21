CREATE TABLE collection_refresh (
 id uuid PRIMARY KEY,
 state text NOT NULL CHECK(state IN ('QUEUED','RUNNING','FINISHED','PARTIAL','FAILED')),
 created_at timestamptz NOT NULL DEFAULT now(), started_at timestamptz, finished_at timestamptz,
 sources jsonb NOT NULL, results jsonb NOT NULL DEFAULT '[]', current_source varchar(80),
 fencing_token uuid, lease_until timestamptz, attempts integer NOT NULL DEFAULT 0,
 failure_code varchar(80)
);
CREATE UNIQUE INDEX collection_refresh_single_active ON collection_refresh((true))
 WHERE state IN ('QUEUED','RUNNING');
CREATE INDEX collection_refresh_recent ON collection_refresh(created_at DESC);
