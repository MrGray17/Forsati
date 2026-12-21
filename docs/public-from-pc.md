# Partager Forsati depuis ce PC

Double-cliquer sur **Publier-Forsati.cmd**, à la racine du projet. Le script vérifie Docker et les services locaux, construit la version courante, puis démarre une passerelle et un tunnel Cloudflare. Le lien HTTPS est affiché et ouvert dans le navigateur ; sa dernière valeur se trouve dans `.tools/public-url.txt`. Aucun compte Cloudflare, nom de domaine ou port entrant de la box n’est nécessaire pour ce tunnel temporaire.

Le PC doit rester allumé, connecté à Internet, avec Docker actif. Une mise en veille ou une interruption du tunnel coupe le partage. Le lien peut changer après redémarrage du tunnel. Il s’agit d’un accès public temporaire pour partager/tester le projet, sans garantie de disponibilité ; un domaine stable demanderait un tunnel nommé et une configuration Cloudflare supplémentaire. Voir [la documentation officielle](https://developers.cloudflare.com/tunnel/get-started/quick-tunnels/).

Double-cliquer sur **Arreter-Partage.cmd** ferme l’accès public tout en gardant `http://localhost:3000` et les données locales disponibles. Pour retrouver le lien sans modifier l’application : lire `.tools/public-url.txt`. Pour redémarrer sans reconstruire : `powershell -File scripts/start-public.ps1 -SkipBuild -OpenBrowser`.

## Périmètre du partage

Le projet Compose `forsati-public` ajoute deux conteneurs sans port publié : une passerelle nginx et `cloudflared`. Seul le frontend Forsati est servi ; PostgreSQL, ML, scraper, métriques du tunnel et endpoints internes ne sont pas exposés. L’API d’administration est bloquée sur le lien public ; utiliser l’interface locale pour administrer les sources. La passerelle applique des limites par adresse IP, n’accepte le champ Cloudflare de l’adresse client que depuis le conteneur tunnel à son adresse dédiée, supprime les en-têtes internes et désactive ses journaux d’accès. Le limiteur applicatif existant reste conservateur et partagé derrière le proxy ; aucune limitation distribuée n’est revendiquée.

Les conteneurs de partage ont un système de fichiers en lecture seule, des limites mémoire/processus et aucune capacité Linux supplémentaire. Le collecteur conserve les permissions existantes ; la publication ne réactive aucune source. Les descriptions, profils et comptes existants restent dans la base locale ; aucune copie de cette base n’est envoyée comme artefact de déploiement. Le trafic public HTTPS, y compris les requêtes des utilisateurs, transite par Cloudflare : ce fonctionnement doit être pris en compte avant une exploitation publique permanente avec de vrais candidats. Les permissions de réutilisation des sources et les procédures de données personnelles restent à examiner pour une exploitation permanente.

L’analyse PDF s’effectue dans une JVM séparée, sans variables d’environnement contenant les secrets applicatifs, avec heap de 96 Mo, durée de dix secondes et deux analyses simultanées maximum. L’entrée est limitée à 5 Mo/30 pages, le texte à 100 000 caractères ; les PDF chiffrés sont rejetés. Aucun texte de CV ni stderr du processus n’est journalisé, aucun fichier CV n’est conservé. Cette isolation de processus ne constitue pas un bac à sable complet du système d’exploitation.

## Sauvegarde locale

Exécuter `powershell -File scripts/backup-local.ps1`. Le script produit un dump PostgreSQL chiffré avec Windows DPAPI dans `backups/`, vérifie un déchiffrement identique puis supprime ses fichiers temporaires. Les fichiers sont exclus de Git. **Le déchiffrement nécessite le compte Windows actuel et ses clés** : cette sauvegarde locale ne remplace pas une sauvegarde externe sécurisée ni un test complet de restauration. Ne pas supprimer les volumes Docker. Le script d’arrêt du partage ne touche pas aux volumes de données.

## Mise à jour et diagnostic

Arrêter le partage avant une maintenance du backend, puis relancer Publier-Forsati.cmd. Pour inspecter les conteneurs publics :

```powershell
docker compose --env-file .tools/public-tunnel.env -f docker-compose.public.yml ps
docker compose --env-file .tools/public-tunnel.env -f docker-compose.public.yml logs --tail 30 tunnel
```

L’image officielle du tunnel est résolue à un digest immuable lors du premier démarrage et enregistrée dans `.tools/public-tunnel.env`. Sa mise à jour doit être volontaire et vérifiée. Aucun transfert Git, achat de domaine ou serveur payant n’est effectué.
