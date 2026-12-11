ALTER TABLE sources ADD COLUMN expires_on date;
ALTER TABLE sources ADD CONSTRAINT approval_evidence CHECK(NOT enabled OR (authorization_status='AUTHORIZED' AND length(evidence)>20 AND verified_on IS NOT NULL AND expires_on IS NOT NULL));
