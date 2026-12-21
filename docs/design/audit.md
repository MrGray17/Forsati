# Forsati — audit de la refonte

**12 décembre 2026.** La refonte Chocolate Truffle est implémentée et vérifiée localement. L'application compilée est accessible sur **http://localhost:3000**. Les limites globales du projet restent détaillées dans [l'audit d'ingénierie](../final-audit.md).

## Résultat vérifié

- Palette définitive et deux thèmes, Instrument Serif / Manrope auto-hébergées sous OFL, composition éditoriale et composants partagés. [Design system](design-system.md).
- Recherche métier/entreprise/compétence, ville, opportunité, domaine et contrat ; filtres transmissibles dans l'URL ; favoris réellement persistés et comparaison de deux à trois offres.
- États sans données, chargement, erreur avec nouvelle tentative, notifications, navigation mobile et dialogues accessibles au clavier.
- **58 tests Java**, sans échec ni test ignoré ; **2 tests Vitest** ; lint et compilation TypeScript stricte réussis. **24 tests Playwright** réussis contre les services Docker réels, aux quatre largeurs. Le parcours candidat inclut le PDF synthétique, la confirmation explicite et la suppression du compte. [Exécution](../test-execution.md).
- **88 captures** de 22 écrans/états à **1440, 1024, 768 et 390 px**. Aucun débordement horizontal du document, aucune erreur JavaScript et aucune violation axe détectée sur les règles WCAG 2 A/AA et 2.1 A/AA sélectionnées. [Résultats détaillés](visual-results.json) · [Galerie](gallery.html).
- **34 paires de contraste** réussissent les seuils mesurés : 4,5:1 pour le texte normal et 3:1 pour les contours de contrôle/focus. Les décorations ne sont pas présentées comme du texte informatif. [Mesures](contrast.json).
- Le clavier révèle le lien d'évitement ; Échap ferme le menu et restitue le focus. Les tests vérifient le dialogue, son confinement du focus et sa fermeture. Les polices chargées, les requêtes locales et le mode mouvement réduit sont mesurés aux quatre largeurs. [Preuves](font-motion-keyboard.json).
- Cinq services Docker sains. La vérification initiale de refonte a été réalisée sur une base vide ; une collecte réelle ultérieure a ajouté 110 opportunités et activé trois sources. Les comptes créés pour les tests ont été supprimés, le compte utilisateur conservé. [État réel](../evidence/startup.json). Audit npm : aucune vulnérabilité connue signalée dans le relevé, outils de développement inclus. [Relevé](npm-audit.json).

## Périmètre des captures et inspection

Accueil clair/sombre ; exploration vide, remplie et sombre ; fiche ; connexion/inscription ; observatoire vide/rempli ; vue d'ensemble candidat ; profil ; CV ; correspondances ; compétences ; favoris ; alertes ; administration ; comparaison ; page absente ; chargement et erreur. Les planches des quatre largeurs ont été inspectées, avec ouverture des vues détaillées pour les défauts et les formulaires. Les captures remplacées ont été revérifiées après correction.

Les états publics vides proviennent de l'application réellement vide. Les vues remplies et privées utilisent des interceptions réseau explicitement synthétiques, portant une mention visible **DONNÉES SYNTHÉTIQUES · TEST VISUEL**. Les captures ne constituent ni un corpus réel, ni une validation de modèle, ni une authentification administrateur réussie. Les parcours candidat fonctionnels utilisent séparément les vrais services. La matrice a été capturée sur Vite, puis l'accueil clair/sombre, l'exploration vide, le profil et la comparaison ont été revérifiés sur le conteneur compilé ; chaque résultat indique son origine. Les tests fonctionnels finaux s'exécutent sur ce conteneur.

## Défauts corrigés pendant l'inspection

1. Ordre de chargement CSS : les anciennes règles écrasaient les polices éditoriales. Un unique point d'entrée CSS impose désormais la cascade.
2. Collision entre le logo `.brand` et les badges de domaine : les styles du logo sont limités aux liens de marque.
3. Case de comparaison empilée au-dessus de son libellé : alignement horizontal et zone d'interaction corrigés.
4. Monogramme du panneau d'accueil trop proche du bord, hiérarchie du titre de l'observatoire et espacements mobiles ajustés.
5. Lien d'évitement hors écran apparaissant dans certaines captures longues après défilement : masquage explicite hors focus, maintien de son accès clavier.
6. Retour du focus du menu, état partagé des favoris et nom accessible du groupe de statistiques corrigés. Navigation privée identifiée comme un véritable élément `nav`.
7. Recherche par compétence ajoutée au backend avec SQL paramétré et contrat OpenAPI ; compte non lu et résultats des alertes rendus cohérents. Vérification PostgreSQL dédiée, y compris une tentative d'injection.

## Lecture critique et limites

Le résultat privilégie la typographie, les lignes, les surfaces mates et une hiérarchie éditoriale. Les formulaires, tableaux et vues privées gardent une densité plus utilitaire que l'accueil. Les petits libellés secondaires et l'espace disponible devront encore être confrontés à de vrais utilisateurs. Aucun score subjectif de type « 10/10 », prix de design ou résultat d'étude n'est revendiqué.

Axe conserve des vérifications **incomplètes** pour des éléments partiellement masqués dans les navigations/tableaux défilants et pour le monogramme décoratif d'une seule lettre. Les couleurs correspondantes utilisent les paires mesurées ; les zones défilantes restent consultables et leurs éléments atteignables au clavier. Le monogramme est décoratif et masqué aux technologies d'assistance. Ces vérifications humaines et limites sont conservées dans les résultats, sans les effacer pour améliorer le bilan automatique. Un premier nom ARIA posé sur un conteneur générique a été corrigé par un rôle de groupe.

Les contrôles ont été exécutés sur Chromium local et des tailles de viewport, sans appareils physiques, Safari/Firefox, lecteur d'écran humain ni étude d'utilisabilité. Il s'agit d'une validation locale documentée, **pas d'une certification complète WCAG**. Les métadonnées publiques, les contrôles et les polices sont en place ; l'application reste une SPA, sans rendu serveur ni audit Lighthouse revendiqué. Taille de production mesurée : environ 316 ko de JavaScript avant compression, 98 ko gzip, et trois polices totalisant 67,7 ko. Aucun score Core Web Vitals n'est inventé.

Après confirmation de la règle opérateur par l’utilisateur, trois sources publiques ont été collectées et contrôlées mécaniquement ; les labels indépendants et la validation réelle du modèle restent manquants. Voir [l’inventaire des sources](../morocco-sources.md) et [les vérifications sur données réelles](../evidence/live-ui-verification.json). Les 88 vues de la galerie sont l’instantané initial de refonte ; les captures actuelles sont dans evidence/live-ui. La livraison locale ne constitue pas un déploiement public. Aucun push n'a été effectué.

Actualisation manuelle : les captures réelles à 1440/1024/768/390 ont été inspectées, avec un bouton aligné au statut sur grand écran et occupant la largeur disponible sur mobile. Aucun débordement de document ni erreur JavaScript ; axe ne rapporte aucune violation aux quatre largeurs. Les résultats détaillés sont dans [la preuve détaillée](../evidence/manual-refresh.json). La première analyse avait détecté un saut de h1 vers les titres h3 des annonces : un h2 accessible « Résultats de la recherche » a corrigé la hiérarchie. Le suivi, les filtres et les dates de publication ont été vérifiés sur une collecte réelle, sans interception réseau. Ces contrôles concernent Chromium et ne remplacent pas une étude humaine d’accessibilité.
