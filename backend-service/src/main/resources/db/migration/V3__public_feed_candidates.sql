-- Candidate registration is independent from operator approval. No source is enabled by migration.
INSERT INTO sources(id,name,url) VALUES
 ('credit-maroc','Crédit du Maroc (RSS officiel)','https://creditdumaroc-career.talent-soft.com/'),
 ('jawb','Jawb.ma (RSS public)','https://jawb.ma/rss')
ON CONFLICT(id) DO NOTHING;
UPDATE sources SET url='https://www.emploi-public.ma/fr/'
WHERE id='emploi-public' AND url='https://emploi-public.ma/';
