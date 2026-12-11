CREATE TABLE sources(id varchar(80) PRIMARY KEY, name text NOT NULL, url text NOT NULL, enabled boolean NOT NULL DEFAULT false,
 authorization_status text NOT NULL DEFAULT 'PENDING_PERMISSION', evidence text, verified_on date);
INSERT INTO sources(id,name,url) VALUES
 ('cih','CIH Bank','https://recrutement.cihbank.ma/front-offres.html'),('alten','ALTEN / SmartRecruiters','https://careers.smartrecruiters.com/ALTEN'),
 ('capgemini','Capgemini','https://www.capgemini.com/ma-en/careers/join-us/'),('ocp','OCP','https://careers.ocpgroup.ma/fr'),
 ('orange','Orange Maroc','https://orange.jobs/fr/fr/afrique-moyen-orient/maroc'),('stage','Stage.ma','https://stage.ma/offres-stage'),
 ('stagiaires','Stagiaires.ma','https://www.stagiaires.ma/'),('rekrute','ReKrute','https://www.rekrute.com/'),
 ('emploi','Emploi.ma','https://www.emploi.ma/'),('emploi-public','Emploi public','https://emploi-public.ma/');
UPDATE sources SET authorization_status='RESTRICTED',evidence='https://api.smartrecruiters.com/robots.txt : User-agent * Disallow /',verified_on='2026-12-11' WHERE id='alten';
UPDATE sources SET authorization_status='RESTRICTED',evidence='Automated robots restricted; explicit permission required',verified_on='2026-12-11' WHERE id='emploi';
CREATE TABLE jobs(id uuid PRIMARY KEY,source_id varchar(80) NOT NULL REFERENCES sources(id),source_record_id varchar(200) NOT NULL,
 title varchar(300) NOT NULL, company varchar(300),city varchar(120),opportunity_type varchar(80),contract_type varchar(80),
 facts jsonb NOT NULL,content_hash char(64) NOT NULL,revision integer NOT NULL DEFAULT 1 CHECK(revision>0),
 status text NOT NULL DEFAULT 'ACTIVE' CHECK(status IN('ACTIVE','EXPIRED')),
 classification_status text NOT NULL DEFAULT 'PENDING' CHECK(classification_status IN('PENDING','CLASSIFIED','UNVALIDATED','FAILED')),
 prediction jsonb,first_collected_at timestamptz NOT NULL DEFAULT now(),last_observed_at timestamptz NOT NULL DEFAULT now(),
 UNIQUE(source_id,source_record_id));
CREATE INDEX jobs_filter ON jobs(status,city,opportunity_type,first_collected_at DESC,id);
CREATE INDEX jobs_text ON jobs USING gin(to_tsvector('simple',title || ' ' || coalesce(company,'')));
CREATE TABLE classification_work(id uuid PRIMARY KEY,job_id uuid NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
 revision integer NOT NULL CHECK(revision>0),state text NOT NULL DEFAULT 'PENDING' CHECK(state IN('PENDING','LEASED','DONE','FAILED','SUPERSEDED')),
 attempts integer NOT NULL DEFAULT 0 CHECK(attempts>=0),available_at timestamptz NOT NULL DEFAULT now(),lease_until timestamptz,
 token uuid,last_error varchar(80),UNIQUE(job_id,revision));
CREATE INDEX work_ready ON classification_work(available_at) WHERE state IN('PENDING','LEASED');
CREATE TABLE ingestion_runs(id uuid PRIMARY KEY,source_id varchar(80) NOT NULL REFERENCES sources(id),started_at timestamptz NOT NULL DEFAULT now(),
 finished_at timestamptz,status text NOT NULL,report jsonb NOT NULL DEFAULT '{}');
CREATE TABLE quarantine(id uuid PRIMARY KEY,source_id varchar(80),reason varchar(200) NOT NULL,created_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE accounts(id uuid PRIMARY KEY,email varchar(254) NOT NULL UNIQUE,password_hash text NOT NULL,
 role text NOT NULL DEFAULT 'CANDIDATE' CHECK(role IN('CANDIDATE','ADMIN')),created_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE sessions(token_hash char(64) PRIMARY KEY,user_id uuid NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,expires_at timestamptz NOT NULL);
CREATE INDEX sessions_expiry ON sessions(expires_at);
CREATE TABLE profiles(user_id uuid PRIMARY KEY REFERENCES accounts(id) ON DELETE CASCADE,version integer NOT NULL DEFAULT 0 CHECK(version>=0),
 data jsonb NOT NULL DEFAULT '{}',updated_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE favorites(user_id uuid REFERENCES accounts(id) ON DELETE CASCADE,job_id uuid REFERENCES jobs(id) ON DELETE CASCADE,created_at timestamptz NOT NULL DEFAULT now(),PRIMARY KEY(user_id,job_id));
CREATE TABLE alerts(id uuid PRIMARY KEY,user_id uuid NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,query varchar(200) NOT NULL,
 city varchar(120),created_at timestamptz NOT NULL DEFAULT now(),last_read_at timestamptz NOT NULL DEFAULT now());
