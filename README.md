# Forsati

Forsati aide les étudiants, jeunes diplômés et candidats à trouver des offres d’emploi, des stages et des concours au Maroc. Le projet a été réalisé dans le cadre de l’ENSA Kénitra.

## Installer sur Windows

Installe [Docker Desktop](https://docs.docker.com/desktop/setup/install/windows-install/) avec Docker Compose v2, lance-le, puis ouvre PowerShell. La première construction télécharge les images et dépendances.

```powershell
git clone https://github.com/MrGray17/Forsati.git
cd Forsati
if (!(Test-Path .env)) { .\scripts\init-env.ps1 }
docker compose up --build -d --wait
docker compose ps
```

Ouvre [Forsati sur localhost](http://localhost:3000). Le fichier `.env` contient les secrets propres à ton installation. Garde-le hors de Git. Pour arrêter l’application et conserver ses données, utilise `docker compose stop`.

**Une nouvelle installation démarre sans offres ni comptes.** Le dernier environnement vérifié contenait 111 offres issues de CIH, Crédit du Maroc et Jawb. Ces données ne sont pas incluses dans le dépôt.

## Utiliser la plateforme

1. **Explorer les offres.** Recherche par intitulé, entreprise ou compétence. Affine par ville, type d’opportunité, domaine et contrat. Depuis une fiche, suis le lien vers le site source pour postuler.
2. **Comparer.** Coche deux ou trois annonces, puis ouvre **Comparer** pour consulter côte à côte les informations disponibles.
3. **Créer un compte.** Depuis **Connexion**, crée ton compte pour enregistrer des offres et retrouver tes favoris dans **Mon espace**.
4. **Compléter ton profil.** Renseigne tes compétences et préférences. L’analyse d’un CV PDF facultatif propose des compétences à corriger. Elles sont ajoutées à ton profil après confirmation et enregistrement.
5. **Suivre les opportunités.** Crée des alertes par mot-clé dans ton espace. Consulte la page **Le marché** pour voir les statistiques calculées à partir des offres disponibles.
6. **Actualiser les offres.** Une fois connecté, clique sur **Actualiser les offres**. La progression s’affiche, puis la liste se recharge en gardant tes filtres. Les demandes simultanées sont regroupées et un délai de cinq minutes s’applique entre deux collectes. Les dates de publication viennent des sources. [Fonctionnement de l’actualisation](docs/manual-refresh.md)

## Administrer les sources

Pour créer le premier compte administrateur, renseigne `ADMIN_EMAIL` et `ADMIN_PASSWORD` dans le fichier local `.env`, puis démarre le backend ou recrée son conteneur avec `docker compose up -d --force-recreate backend`. Connecte-toi sur le site local et ouvre `/admin`.

Le registre contient 25 sources. Seules les sources dotées d’un connecteur opérationnel et d’une approbation opérateur valide peuvent alimenter le site. Avant activation, consigne une revue datée des règles applicables et du périmètre d’usage. La collecte planifiée se déclenche à 04 h 00, heure de Casablanca. [Registre et décisions](docs/data-sources.md) · [Inventaire](docs/morocco-sources.md)

## Partager depuis ton PC

Double-clique sur **Publier-Forsati.cmd** pour obtenir un lien HTTPS temporaire. Le lien fonctionne tant que le PC reste allumé et connecté et que Docker tourne. Il peut changer au redémarrage du tunnel. **Arreter-Partage.cmd** ferme l’accès Internet. L’administration se fait depuis localhost. [Guide de partage et de sauvegarde](docs/public-from-pc.md)

## Architecture

| Module | Rôle |
| --- | --- |
| frontend | Interface responsive React et TypeScript, identité Chocolate Truffle |
| backend-service | API Spring Boot, comptes, offres et tâches persistantes. Accès exclusif à PostgreSQL via JDBC et migrations Flyway |
| scraper-service | Collecte des sources approuvées et livraison persistante des résultats |
| ml-service | Extraction de compétences, entraînement et classification Weka |
| contracts | Contrats Java et schémas OpenAPI |
| admin-desktop | Client d’administration JavaFX |

[Architecture et diagrammes](docs/architecture.md) · [API OpenAPI](contracts/openapi.json) · [Design et accessibilité](docs/design/audit.md)

## Développer et vérifier

Utilise Java 21 et Node.js 24 pour travailler hors Docker.

```powershell
.\mvnw.cmd -B -ntp verify
cd frontend
npm ci
npm run lint
npm run build
npm test
npx playwright install chromium --no-shell
npm run e2e
```

Les tests d’intégration Java exigent une base PostgreSQL **isolée**, configurée via `TEST_DATABASE_URL` et `TEST_DATABASE_PASSWORD`. Ils modifient leurs tables de test. Les parcours navigateur avec API réelle exigent un environnement de test isolé, `E2E_REAL_BACKEND=1` et `E2E_BASE_URL` pointant vers son frontend. [Spécification des tests](docs/test-specification.md) · [Résultats enregistrés](docs/test-execution.md)

Le dernier bilan consigne 74 tests Java et 36 tests navigateur réussis. La qualité du modèle reste à valider avec des annotations humaines indépendantes. Le partage temporaire a été vérifié et l’exploitation publique permanente a des prérequis détaillés dans l’audit. [Audit de livraison](docs/final-audit.md) · [Sécurité et confidentialité](docs/security-privacy.md)

Équipe : El Yazid Hammoubel, Chaimae Chabab, Hasna Hani et Rokaya Lachhab. Encadrement : professeur Aniss Moumen.
