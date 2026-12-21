-- Published RSS is accessible, while the source limits reuse to personal/private/non-commercial use.
-- A shared recruitment service must not treat feed availability as a blanket reuse license.
UPDATE sources SET integration_status='BLOCKED_POLICY',authorization_status='RESTRICTED',
 integration_notes='RSS général et RSS stages répondent en HTTP 200. La politique limite la reproduction à un usage personnel, privé et non commercial avec attribution/date. Valider un accord de syndication pour un service partagé ; ne pas contourner les pages HTML qui refusent l’accès.',
 evidence='https://www.dreamjob.ma/privacy-policy ; https://www.dreamjob.ma/feed/ ; https://www.dreamjob.ma/stage/feed/',verified_on='2026-12-12'
WHERE id IN ('dreamjob','dreamjob-stages') AND NOT enabled;
