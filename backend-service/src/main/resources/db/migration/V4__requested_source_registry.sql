-- Register every user-requested source without inventing job records or enabling unreviewed access.
ALTER TABLE sources ADD COLUMN integration_status text NOT NULL DEFAULT 'NOT_IMPLEMENTED';
ALTER TABLE sources ADD COLUMN integration_notes text;
ALTER TABLE sources ADD COLUMN priority text NOT NULL DEFAULT 'HIGH';

INSERT INTO sources(id,name,url,priority) VALUES
 ('dreamjob','Dreamjob.ma','https://www.dreamjob.ma/','VERY_HIGH'),
 ('dreamjob-stages','Dreamjob — Stages','https://www.dreamjob.ma/stage/','VERY_HIGH'),
 ('jobzyn','Jobzyn','https://www.jobzyn.com/','HIGH'),
 ('anapec','ANAPEC','https://www.anapec.org/','HIGH'),
 ('les-talents','LesTalents.ma','https://lestalents.ma/candidats','HIGH'),
 ('marocannonces','MarocAnnonces','https://www.marocannonces.com/','MEDIUM'),
 ('deloitte','Deloitte','https://www.deloitte.com/','HIGH'),
 ('attijariwafa','Attijariwafa bank','https://www.attijariwafabank.com/','HIGH'),
 ('oracle','Oracle','https://careers.oracle.com/','HIGH'),
 ('jesa','JESA','https://www.jesagroup.com/','HIGH'),
 ('renault','Renault Group','https://www.renaultgroup.com/','HIGH'),
 ('stellantis','Stellantis','https://careers.stellantis.com/','HIGH'),
 ('safran','Safran','https://www.safran-group.com/jobs','HIGH')
ON CONFLICT(id) DO NOTHING;

UPDATE sources SET priority='VERY_HIGH' WHERE id IN ('stage','stagiaires');
UPDATE sources SET integration_status='READY',integration_notes='Connecteur testé ; activation soumise à la décision opérateur datée et aux règles de la source.'
WHERE id IN ('cih','credit-maroc','jawb');
UPDATE sources SET url='https://www.alten.ma/rejoignez-nous/',integration_status='ALTERNATIVE_REVIEW',
 integration_notes='Portail HTML officiel identifié ; API SmartRecruiters restreinte. Vérifier les règles du portail avant un connecteur HTML distinct.'
WHERE id='alten' AND NOT enabled;
UPDATE sources SET integration_status='BLOCKED_POLICY',authorization_status='RESTRICTED',
 integration_notes='Extraction automatisée interdite par les CGU. Solution : flux ou accord de syndication fourni par la source.',
 evidence='https://stage.ma/cgu-cgv',verified_on='2026-12-12'
WHERE id='stage' AND NOT enabled;
UPDATE sources SET integration_status='BLOCKED_POLICY',authorization_status='RESTRICTED',
 integration_notes='Extraction des bases et rediffusion limitées par les mentions légales. Solution : accord ou flux de syndication officiel.',
 evidence='https://www.rekrute.com/mentions-legales.html',verified_on='2026-12-12'
WHERE id='rekrute' AND NOT enabled;
UPDATE sources SET integration_status='BLOCKED_POLICY',integration_notes='Reproduction ou réutilisation encadrée. Obtenir un canal autorisé avant activation.'
WHERE id IN ('orange','capgemini','emploi') AND NOT enabled;
UPDATE sources SET integration_status='TLS_REVIEW',integration_notes='URL officielle www corrigée ; chaîne TLS non validée depuis le collecteur. Ne pas désactiver la vérification TLS.'
WHERE id='emploi-public' AND NOT enabled;
UPDATE sources SET integration_notes='Rendu JavaScript et conditions de réutilisation à vérifier ; rechercher un flux public documenté.'
WHERE id='stagiaires' AND NOT enabled;
UPDATE sources SET integration_notes='Flux RSS repéré ; distinguer offres, concours, résultats et convocations. Conditions et parseur à vérifier.'
WHERE id IN ('dreamjob','dreamjob-stages');
UPDATE sources SET integration_notes='Vérifier le lien carrière exact, les règles et le filtre Maroc avant de développer et activer le connecteur.'
WHERE integration_notes IS NULL;
