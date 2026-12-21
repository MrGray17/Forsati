# Sources marocaines — inventaire et solutions

Recherche du 12 décembre 2026 : **131 adresses candidates**, **25 sources enregistrées dans Forsati**. Ce relevé ne prétend pas recenser toutes les sources existantes, ni transformer les sites accessibles en intégrations opérationnelles. Les pages d’accueil candidates et portails internationaux demandent encore la vérification du lien carrière et du périmètre Maroc.

[CSV filtrable](morocco-sources.csv) · [Résultats HTTP/robots et redirections](evidence/morocco-source-discovery.json) · [Collectes réelles](evidence/source-live-verification.json).

## Collecte et restrictions

Les 23 entrées demandées sont présentes dans le registre ; Crédit du Maroc et Jawb ajoutent deux sources. CIH : 40 offres ; Crédit du Maroc : 20 ; Jawb : 51. Total conservé : 111. Les autres sources restent séparées entre préparation technique et restrictions de réutilisation. L’approbation opérateur découle de la confirmation utilisateur du 12 décembre ; aucune licence écrite des ayants droit n’est inventée. Révision de cette approbation : 11 janvier 2027 ([revue opérateur](evidence/operator-policy-review.json)).

## Solutions vérifiées ou proposées

| Source | État | Solution / limite |
| --- | --- | --- |
| CIH Bank | OPERATIONAL | Corrigé : contrat de date JDBC → ISO calendrier, parseur HTML vérifié, robots contrôlés à chaque chemin ; 40 offres collectées. |
| Crédit du Maroc (RSS officiel) | OPERATIONAL | Corrigé : domaine externe officiel avec TLS valide et RSS publié. Domaine employee interne exclu ; aucune désactivation TLS. |
| Jawb.ma (RSS public) | OPERATIONAL | Corrigé : RSS public publié utilisé ; /api/ reste interdit par robots et n’est jamais appelé. |
| ReKrute | POLICY_BLOCK | Blocage de réutilisation confirmé dans les mentions légales ; accord ou flux de syndication requis. |
| Stage.ma | POLICY_BLOCK | Extraction automatisée expressément interdite ; demander un flux/partenariat autorisé, sans contourner le site. |
| ALTEN / SmartRecruiters | POLICY_BLOCK | Portail HTML officiel trouvé ; sa réutilisation exige aussi un accord écrit. API partenaire documentée avec identifiant officiel à obtenir. |
| Orange Maroc | POLICY_BLOCK | CGU interdisant la reproduction sans accord et la collecte commerciale ; canal de syndication autorisé nécessaire. |
| Capgemini | POLICY_BLOCK | Copie limitée à un usage personnel non commercial ; l’agrégation/rediffusion exige une base supplémentaire. |
| Emploi.ma | POLICY_BLOCK | Restrictions initiales conservées. API, export recruteur ou accord de syndication à obtenir. |
| Emploi public | TLS_BLOCK | URL www officielle corrigée. Échec de chaîne TLS confirmé avec Java PKIX/AIA et les CA système Node. Faire corriger/fournir la chaîne ou obtenir un flux officiel ; TLS reste vérifié. |
| Dreamjob.ma | POLICY_BLOCK | RSS général HTTP 200 vérifié ; politique limitant la reproduction à un usage personnel, privé et non commercial. Accord requis pour un service partagé ; filtrer annonces/résultats. |
| Dreamjob — Stages | POLICY_BLOCK | RSS stages HTTP 200 vérifié malgré le refus HTML ; usage privé/personnel seulement selon la politique. Accord de syndication pour un service partagé ; éviter les doublons avec le flux général. |
| Stagiaires.ma | RENDERING_REVIEW | Page de recherche à rendu JavaScript ; analyser les règles et un flux officiel avant une éventuelle automatisation du navigateur. |

Pour les erreurs de certificat, les essais avec la validation PKIX/AIA Java et les CA système Node ont échoué sur les domaines concernés : ces options ne constituent donc pas une correction validée. Crédit du Maroc dispose d’un domaine externe officiel fonctionnel ; aucune équivalence n’est inventée pour Emploi public. Les espaces employee, CV et candidatures sont exclus.

## Catalogue

HTTP HEAD et robots GET seulement pour la découverte. 200 signifie accessible au contrôle, pas droit de collecte, ni existence d’offres actives. Les redirections sont des diagnostics de transport ; elles ne valident pas les annonces.

### Agrégateurs

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Job212 | [Ouvrir](https://job212.ma/entreprises/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| JobRadar | [Ouvrir](https://www.jobradar.ma/entreprises) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Jobrapido Maroc | [Ouvrir](https://ma.jobrapido.com/) | URL_REVIEW — Retrouver le lien carrière officiel actuel ; une ancienne URL ou un résultat historique ne prouve pas une source active. |
| Jobwatch | [Ouvrir](https://jobwatch.ma/fr/companies) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Jooble Maroc | [Ouvrir](https://ma.jooble.org/) | ACCESS_REVIEW — Respecter le refus ou Retry-After ; rechercher une API/RSS documentée ou un accord, sans proxy ni identité empruntée. |
| Lkiti | [Ouvrir](https://lkiti.ma/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Optioncarriere Maroc | [Ouvrir](https://www.optioncarriere.ma/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Postule | [Ouvrir](https://www.postule.ma/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| WadifaPublic | [Ouvrir](https://www.wadifapublic.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |

### Assurance

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| AXA Maroc | [Ouvrir](https://www.axa.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Sanlam Maroc | [Ouvrir](https://www.sanlam.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Wafa Assurance | [Ouvrir](https://www.wafaassurance.ma/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |

### Banques

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Al Barid Bank | [Ouvrir](https://www.albaridbank.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Attijariwafa bank | [Ouvrir](https://www.attijariwafabank.com/fr/emploi-carrieres) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Bank of Africa | [Ouvrir](https://www.bankofafrica.ma/fr/groupe/nous-rejoindre) | ACCESS_REVIEW — Respecter le refus ou Retry-After ; rechercher une API/RSS documentée ou un accord, sans proxy ni identité empruntée. |
| Banque Populaire | [Ouvrir](https://bcp-cand.talent-soft.com/accueil.aspx) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| CFG Bank | [Ouvrir](https://www.cfgbank.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| CIH Bank | [Ouvrir](https://recrutement.cihbank.ma/front-offres.html) | OPERATIONAL — Corrigé : contrat de date JDBC → ISO calendrier, parseur HTML vérifié, robots contrôlés à chaque chemin ; 40 offres collectées. |
| Crédit Agricole du Maroc | [Ouvrir](https://www.creditagricole.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Crédit du Maroc | [Ouvrir](https://creditdumaroc-career.talent-soft.com/offre-de-emploi/tous-les-flux-rss.aspx) | OPERATIONAL — Corrigé : domaine externe officiel avec TLS valide et RSS publié. Domaine employee interne exclu ; aucune désactivation TLS. |

### Cabinets

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Adecco Maroc | [Ouvrir](https://www.adecco.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Brain Management | [Ouvrir](https://www.brain-management.com/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |
| Diorh | [Ouvrir](https://www.diorh.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Manpower Maroc | [Ouvrir](https://www.manpower-maroc.com/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |
| Michael Page Maroc | [Ouvrir](https://www.michaelpageafrica.com/fr/jobs/morocco) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| RH Performance | [Ouvrir](https://www.rh-performance.fr/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Tectra | [Ouvrir](https://talent-tectra.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |

### Centres appels

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Concentrix | [Ouvrir](https://careers.concentrix.com/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |
| Foundever | [Ouvrir](https://jobs.foundever.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Intelcia | [Ouvrir](https://www.intelcia.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Moncallcenter | [Ouvrir](https://www.moncallcenter.ma/offres-emploi/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| TP | [Ouvrir](https://www.tp.com/fr-fr/carrieres/) | URL_REVIEW — Retrouver le lien carrière officiel actuel ; une ancienne URL ou un résultat historique ne prouve pas une source active. |

### Conseil

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Deloitte | [Ouvrir](https://www.deloitte.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |

### Distribution

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| BIM Maroc | [Ouvrir](https://www.bim.ma/) | REDIRECT_UNRESOLVED — Redirection documentée ; chercher une destination carrière officielle accessible. Aucun contournement. |
| Decathlon Maroc | [Ouvrir](https://www.decathlon.ma/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |
| LabelVie | [Ouvrir](https://www.labelvie.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Marjane | [Ouvrir](https://www.marjanegroup.ma/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |

### Enseignement

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Al Akhawayn | [Ouvrir](https://www.aui.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| UIR | [Ouvrir](https://www.uir.ac.ma/) | TRANSPORT_REVIEW — Identifier un domaine carrière officiel avec certificat valide ou faire corriger la chaîne ; conserver la vérification TLS. |
| UM6P | [Ouvrir](https://www.um6p.ma/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |
| UM6P Physical Sciences | [Ouvrir](https://physicsschool.um6p.ma/?page_id=2586) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| UM6P Vanguard | [Ouvrir](https://vanguard.um6p.ma/en/careers/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Université Ibn Tofail | [Ouvrir](https://www.uit.ac.ma/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |

### Industrie

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Alstom | [Ouvrir](https://jobsearch.alstom.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Aptiv | [Ouvrir](https://jobs.aptiv.com/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |
| Ciments du Maroc | [Ouvrir](https://www.cimentsdumaroc.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Cosumar | [Ouvrir](https://www.cosumar.co.ma/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |
| JESA | [Ouvrir](https://www.jesagroup.com/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |
| LafargeHolcim Maroc | [Ouvrir](https://www.lafargeholcim.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Lear | [Ouvrir](https://jobs.lear.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Leoni | [Ouvrir](https://careers.leoni.com/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |
| OCP | [Ouvrir](https://careers.ocpgroup.ma/fr) | ACCESS_REVIEW — Respecter le refus ou Retry-After ; rechercher une API/RSS documentée ou un accord, sans proxy ni identité empruntée. |
| Renault Group | [Ouvrir](https://www.renaultgroup.com/talents/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Safran Maroc | [Ouvrir](https://www.safran-group.com/fr/offres?countries%5B0%5D=1227-maroc) | ACCESS_REVIEW — Respecter le refus ou Retry-After ; rechercher une API/RSS documentée ou un accord, sans proxy ni identité empruntée. |
| Sonasid | [Ouvrir](https://www.sonasid.ma/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |
| Stellantis Carrières | [Ouvrir](https://careers.stellantis.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Stellantis Maroc | [Ouvrir](https://jobs.groupe-psa.com/offre-de-emploi/liste-offres.aspx?country=128) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| TAQA Morocco | [Ouvrir](https://www.taqamorocco.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Yazaki | [Ouvrir](https://jobs.yazaki.com/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |

### International Maroc

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Africawork | [Ouvrir](https://www.africawork.com/) | ACCESS_REVIEW — Respecter le refus ou Retry-After ; rechercher une API/RSS documentée ou un accord, sans proxy ni identité empruntée. |
| Bayt Maroc | [Ouvrir](https://www.bayt.com/en/morocco/jobs/) | ACCESS_REVIEW — Respecter le refus ou Retry-After ; rechercher une API/RSS documentée ou un accord, sans proxy ni identité empruntée. |
| Indeed Maroc | [Ouvrir](https://ma.indeed.com/) | ACCESS_REVIEW — Respecter le refus ou Retry-After ; rechercher une API/RSS documentée ou un accord, sans proxy ni identité empruntée. |
| Tanqeeb Maroc | [Ouvrir](https://maroc.tanqeeb.com/) | REDIRECT_UNRESOLVED — Redirection documentée ; chercher une destination carrière officielle accessible. Aucun contournement. |

### Portails

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Alwadifa Annonce | [Ouvrir](https://www.alwadifa-annonce.ma/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Alwadifa Maroc | [Ouvrir](https://alwadifa-maroc.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Amaljob | [Ouvrir](https://www.amaljob.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Connections | [Ouvrir](https://connections.ma/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Dreamjob | [Ouvrir](https://www.dreamjob.ma/emploi/) | POLICY_BLOCK — RSS général HTTP 200 vérifié ; politique limitant la reproduction à un usage personnel, privé et non commercial. Accord requis pour un service partagé ; filtrer annonces/résultats. |
| Emploi.ma | [Ouvrir](https://www.emploi.ma/) | POLICY_BLOCK — Restrictions initiales conservées. API, export recruteur ou accord de syndication à obtenir. |
| Emploi24 | [Ouvrir](https://emploi24.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Ijob | [Ouvrir](https://ijob.ma/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Jawb | [Ouvrir](https://jawb.ma/rss) | OPERATIONAL — Corrigé : RSS public publié utilisé ; /api/ reste interdit par robots et n’est jamais appelé. |
| Jobs-ma | [Ouvrir](https://www.jobs-ma.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Jobzyn | [Ouvrir](https://www.jobzyn.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| LesTalents.ma | [Ouvrir](https://lestalents.ma/candidats) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Maremploi | [Ouvrir](https://maremploi.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Maroc Emploi | [Ouvrir](https://www.marocemploi.net/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Marocadres | [Ouvrir](https://www.marocadres.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| MarocAnnonces | [Ouvrir](https://www.marocannonces.com/categorie/309/Offres-emploi.html) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Menara Job | [Ouvrir](https://www.m-job.ma/) | TRANSPORT_REVIEW — Identifier un domaine carrière officiel avec certificat valide ou faire corriger la chaîne ; conserver la vérification TLS. |
| Novojob Maroc | [Ouvrir](https://www.novojob.com/maroc) | URL_REVIEW — Retrouver le lien carrière officiel actuel ; une ancienne URL ou un résultat historique ne prouve pas une source active. |
| ReKrute | [Ouvrir](https://www.rekrute.com/) | POLICY_BLOCK — Blocage de réutilisation confirmé dans les mentions légales ; accord ou flux de syndication requis. |

### Public

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| ACAPS | [Ouvrir](https://www.acaps.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| AMMC | [Ouvrir](https://www.ammc.ma/fr/carrieres) | URL_REVIEW — Retrouver le lien carrière officiel actuel ; une ancienne URL ou un résultat historique ne prouve pas une source active. |
| ANAPEC | [Ouvrir](https://anapec.ma/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| ANP | [Ouvrir](https://www.anp.org.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Bank Al-Maghrib | [Ouvrir](https://www.bkam.ma/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |
| CNSS | [Ouvrir](https://www.cnss.ma/) | TRANSPORT_REVIEW — Identifier un domaine carrière officiel avec certificat valide ou faire corriger la chaîne ; conserver la vérification TLS. |
| DGSN recrutement | [Ouvrir](https://recrutement.dgsn.gov.ma/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |
| Emploi Public | [Ouvrir](https://www.emploi-public.ma/fr/) | TLS_BLOCK — URL www officielle corrigée. Échec de chaîne TLS confirmé avec Java PKIX/AIA et les CA système Node. Faire corriger/fournir la chaîne ou obtenir un flux officiel ; TLS reste vérifié. |
| FAR recrutement | [Ouvrir](https://recrutement.far.ma/) | TRANSPORT_REVIEW — Identifier un domaine carrière officiel avec certificat valide ou faire corriger la chaîne ; conserver la vérification TLS. |
| Gendarmerie recrutement | [Ouvrir](https://recrutement.gr.ma/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |
| MASEN | [Ouvrir](https://www.masen.ma/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |
| Ministère Finances | [Ouvrir](https://www.finances.gov.ma/) | REDIRECT_UNRESOLVED — Redirection documentée ; chercher une destination carrière officielle accessible. Aucun contournement. |
| Ministère Justice | [Ouvrir](https://www.justice.gov.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Ministère Santé | [Ouvrir](https://www.sante.gov.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Ministère Transition numérique et Réforme administration | [Ouvrir](https://www.mmsp.gov.ma/) | REDIRECT_UNRESOLVED — Redirection documentée ; chercher une destination carrière officielle accessible. Aucun contournement. |
| OFPPT | [Ouvrir](https://recrutement.ofppt.ma/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| ONCF | [Ouvrir](https://recrutement-oncf.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| ONDA | [Ouvrir](https://www.onda.ma/Je-d%C3%A9couvre-ONDA/Ressources-humaines/Recrutement-2026-Campagne-1/AVIS-DE-RECRUTEMENT-2026) | ACCESS_REVIEW — Respecter le refus ou Retry-After ; rechercher une API/RSS documentée ou un accord, sans proxy ni identité empruntée. |
| ONEE Eau | [Ouvrir](https://www.onep.org.ma/) | REDIRECT_UNRESOLVED — Redirection documentée ; chercher une destination carrière officielle accessible. Aucun contournement. |
| ONEE Electricité | [Ouvrir](https://www.one.org.ma/fr/pages/recrut2026.asp?rec=162026) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |
| Tanger Med | [Ouvrir](https://www.tangermed.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |

### Santé

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Akdital | [Ouvrir](https://www.akdital.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| FM6SS | [Ouvrir](https://www.fm6ss.ma/) | TRANSPORT_REVIEW — Identifier un domaine carrière officiel avec certificat valide ou faire corriger la chaîne ; conserver la vérification TLS. |

### Stages

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Dreamjob Stages | [Ouvrir](https://www.dreamjob.ma/stage/) | POLICY_BLOCK — RSS stages HTTP 200 vérifié malgré le refus HTML ; usage privé/personnel seulement selon la politique. Accord de syndication pour un service partagé ; éviter les doublons avec le flux général. |
| Stage.ma | [Ouvrir](https://stage.ma/offres-stage) | POLICY_BLOCK — Extraction automatisée expressément interdite ; demander un flux/partenariat autorisé, sans contourner le site. |
| Stagiaires.ma | [Ouvrir](https://www.stagiaires.ma/) | RENDERING_REVIEW — Page de recherche à rendu JavaScript ; analyser les règles et un flux officiel avant une éventuelle automatisation du navigateur. |

### Tech

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Adria | [Ouvrir](https://www.adria-bt.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| ALTEN Maroc | [Ouvrir](https://www.alten.ma/rejoignez-nous/) | POLICY_BLOCK — Portail HTML officiel trouvé ; sa réutilisation exige aussi un accord écrit. API partenaire documentée avec identifiant officiel à obtenir. |
| Atos | [Ouvrir](https://jobs.atos.net/fr) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Capgemini Maroc | [Ouvrir](https://www.capgemini.com/ma-en/careers/join-us/) | POLICY_BLOCK — Copie limitée à un usage personnel non commercial ; l’agrégation/rediffusion exige une base supplémentaire. |
| CGI Maroc | [Ouvrir](https://www.cgi.com/maroc/fr/carrieres) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| HPS | [Ouvrir](https://www.hps-worldwide.com/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |
| Involys | [Ouvrir](https://www.involys.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Leyton | [Ouvrir](https://careers.leyton.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Next Data | [Ouvrir](https://ai.nextdata.ma/offres) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Oracle | [Ouvrir](https://careers.oracle.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Sofrecom | [Ouvrir](https://www.sofrecom.com/) | NOT_IMPLEMENTED — Confirmer le site de l’organisation, trouver sa page carrière, puis analyser les règles et son format. |
| SQLI | [Ouvrir](https://www.sqli.com/fr-fr/carrieres) | URL_REVIEW — Retrouver le lien carrière officiel actuel ; une ancienne URL ou un résultat historique ne prouve pas une source active. |

### Tourisme

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Accor Maroc | [Ouvrir](https://careers.accor.com/fr/fr/morocco) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Hilton | [Ouvrir](https://careers.hilton.com/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |
| Hyatt | [Ouvrir](https://careers.hyatt.com/) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |
| Marriott Maroc | [Ouvrir](https://careers.marriott.com/jobs?filter%5Bcountry%5D%5B0%5D=Morocco) | NOT_IMPLEMENTED — Examiner les règles, le filtre Maroc et le schéma public avant un connecteur. |

### Transport

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Air Arabia | [Ouvrir](https://careers.airarabia.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Royal Air Maroc | [Ouvrir](https://www.royalairmaroc.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |

### Télécoms

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Inwi | [Ouvrir](https://www.inwi.ma/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Maroc Telecom | [Ouvrir](https://www.iam.ma/) | ACCESS_REVIEW — Respecter le refus ou Retry-After ; rechercher une API/RSS documentée ou un accord, sans proxy ni identité empruntée. |
| Orange | [Ouvrir](https://orange.jobs/fr/fr/afrique-moyen-orient/maroc) | POLICY_BLOCK — CGU interdisant la reproduction sans accord et la collecte commerciale ; canal de syndication autorisé nécessaire. |

### Télétravail

| Source | Adresse | État / prochaine action |
| --- | --- | --- |
| Injobcareers | [Ouvrir](https://injobcareers.com/) | REDIRECT_RESOLVED_METADATA_ONLY — Redirection HTTPS suivie et destination HTTP 200 vérifiée ; contenu emploi et droits encore à examiner. |
| Teletravail.ma | [Ouvrir](https://teletravail.ma/) | TRANSPORT_REVIEW — Vérifier DNS/disponibilité et le lien officiel récent ; ne pas présenter un domaine inaccessible comme une intégration. |

## Références de règles et canaux officiels

- [Dreamjob — politique de réutilisation](https://www.dreamjob.ma/privacy-policy).
- [Stage.ma — CGU](https://stage.ma/cgu-cgv).
- [ReKrute — mentions légales](https://www.rekrute.com/mentions-legales.html).
- [ALTEN — mentions légales](https://www.alten.ma/mentions-legales/).
- [Orange — CGU](https://orange.jobs/fr/fr/mention-legal-et-cgu).
- [Capgemini — conditions](https://www.capgemini.com/terms-of-use/).
- [Jawb — RSS](https://jawb.ma/rss), [API](https://jawb.ma/api-recrutement), [widget publié](https://jawb.ma/widget), [CGU](https://jawb.ma/cgu).
- [Crédit du Maroc — flux RSS](https://creditdumaroc-career.talent-soft.com/offre-de-emploi/tous-les-flux-rss.aspx), [mentions](https://creditdumaroc-career.talent-soft.com/mention-legale.aspx).
- [SmartRecruiters — flux partenaire documenté](https://developers.smartrecruiters.com/docs/get-job-postings) : identifiant de partenaire requis ; aucun accès anonyme de remplacement n’est revendiqué.
