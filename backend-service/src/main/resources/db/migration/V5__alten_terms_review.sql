-- Fresh review: the official HTML portal also requires prior written agreement for reuse.
UPDATE sources SET integration_status='BLOCKED_POLICY',authorization_status='RESTRICTED',
 integration_notes='Le portail HTML et l’API ont été examinés. Les mentions légales imposent un accord écrit de réutilisation. Solution : syndication autorisée ou API partenaire avec identifiants fournis par la source.',
 evidence='https://www.alten.ma/mentions-legales/ ; https://api.smartrecruiters.com/robots.txt',verified_on='2026-12-12'
WHERE id='alten' AND NOT enabled;
