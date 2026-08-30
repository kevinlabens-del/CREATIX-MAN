# CREATIX'MAN

> Petit. Rétro. Imprévisible. Inoffensif. 👾

CREATIX'MAN est une application Android native de **screenmates rétro partageables**. Elle fait apparaître temporairement un stickman expressif dans l'application ou, après autorisation explicite, au-dessus des autres applications Android.

L'univers mélange desktop toys, assistants animés, pixel art et esthétique informatique 1995–2005. Tous les effets restent visuels, humoristiques, arrêtables et sans action sur les données de l'utilisateur.

## État du projet

Version actuelle : **v0.2.0**

La première version comprend :

- une galerie Compose adaptée au mobile ;
- six sketchs : The Walker, The Fall, Windows Panic, Pixel Attack, The Climber et CREATIX'MAN VS CREATIX'MAN ;
- six scénarios complets de 30 à 38 secondes, découpés en plusieurs actes ;
- un moteur Kotlin générique à pistes multiples ;
- dix-neuf poses, dont saut, suspension, poussée, panique, danse, glissade et coup de pied ;
- des effets de scène simultanés : icônes simulées, portails, projecteurs, éclairs, confettis, lignes de vitesse et grille laser ;
- un rendu stickman procédural rétro sur fond transparent ;
- un overlay Android temporaire avec autorisation système explicite ;
- un bouton `ARRÊTER` séparé qui ne bloque pas les touches du reste de l'écran ;
- une notification de premier plan avec action d'arrêt ;
- un mode aperçu lorsque l'overlay est indisponible ou désactivé ;
- le partage Android standard ;
- la réception de Deep Links sans lancement automatique ;
- un catalogue local et distant contrôlé ;
- des paramètres persistants via DataStore ;
- une page Web de réception ;
- des tests unitaires, Android Lint et des workflows GitHub Actions.

## Prérequis

- Android Studio compatible avec Android Gradle Plugin 8.13 ;
- JDK 17 ;
- Android SDK 36 et Build Tools 36.0.0 ;
- appareil ou émulateur Android 8.0 (API 26) minimum.

## Ouvrir et compiler

1. Cloner le dépôt.
2. Ouvrir sa racine dans Android Studio.
3. Laisser Android Studio synchroniser Gradle et installer le SDK demandé.
4. Sélectionner la configuration `app` puis lancer sur un appareil.

En ligne de commande :

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

L'APK de test est produit dans `app/build/outputs/apk/debug/`.

## Architecture

Le dépôt contient deux modules principaux :

- `engine/` : moteur Kotlin pur, modèle d'actions, timelines, interpolation, événements et sketchs de secours ;
- `app/` : interface Compose, catalogue, rendu Canvas, overlay Android, partage, Deep Links et paramètres.

Les autres répertoires importants sont :

- `catalog/animations.json` : catalogue versionné utilisé localement et comme source distante officielle ;
- `web/` : page d'accueil des liens reçus et redirections des animations ;
- `docs/` : architecture, sécurité, catalogue et configuration des App Links ;
- `.github/workflows/` : CI, release signée et publication de la page Web.

Le flux d'exécution est le suivant :

1. `CatalogRepository` charge le catalogue embarqué.
2. Le JSON est validé par une liste fermée de types d'actions.
3. `CreatixManEngine` transforme les pistes en états d'acteurs à chaque frame.
4. Les effets de scène continuent à évoluer indépendamment des acteurs.
5. `CreatixManView` délègue le dessin à un `CreatixRenderer` remplaçable.
6. Le même moteur alimente l'aperçu intégré ou le service d'overlay.

Voir [l'architecture détaillée](docs/architecture.md).

## Ajouter une animation

Une animation est une ou plusieurs pistes d'acteurs. Chaque piste contient une suite d'actions déclaratives :

```json
{
  "id": "hello-world",
  "name": "HELLO WORLD",
  "version": 2,
  "description": "CREATIX'MAN traverse un parcours rétro et salue.",
  "category": "Classiques",
  "available": true,
  "minAppVersion": 2,
  "accentColor": "#00E5FF",
  "sceneEffects": [
    { "effect": "ICON_GRID", "startMs": 7000, "durationMs": 20000 }
  ],
  "tracks": [
    {
      "actorId": "creatix",
      "actions": [
        { "type": "spawn", "x": -0.1, "y": 0.78 },
        { "type": "move", "toX": 0.35, "toY": 0.78, "durationMs": 3500, "pose": "WALK" },
        { "type": "look", "durationMs": 1500 },
        { "type": "move", "toX": 0.62, "toY": 0.55, "durationMs": 3000, "pose": "CLIMB" },
        { "type": "pose", "pose": "HANG", "durationMs": 2000 },
        { "type": "move", "toX": 0.84, "toY": 0.44, "durationMs": 3000, "pose": "JUMP" },
        { "type": "effect", "effect": "PIXEL_BURST", "durationMs": 2500 },
        { "type": "move", "toX": 0.55, "toY": 0.78, "durationMs": 3500, "pose": "FALL" },
        { "type": "pose", "pose": "GET_UP", "durationMs": 2000 },
        { "type": "pose", "pose": "DANCE", "durationMs": 4000 },
        { "type": "pose", "pose": "WAVE", "durationMs": 2500 },
        { "type": "move", "toX": 1.08, "toY": 0.78, "durationMs": 3000, "pose": "RUN" },
        { "type": "despawn", "toX": 1.15, "toY": 0.78, "durationMs": 1000 }
      ]
    }
  ]
}
```

Le format complet et ses limites sont décrits dans [docs/catalog-format.md](docs/catalog-format.md).

Le catalogue ne contient jamais de Kotlin, DEX, JavaScript exécutable dans Android ou classe à charger. Une action inconnue, trop longue, trop nombreuse ou hors limites est refusée avant mise en cache.

Chaque sketch publié doit durer entre 30 et 120 secondes. Le décor `ICON_GRID` dessine uniquement des icônes rétro fictives aux coordonnées du parcours : CREATIX'MAN ne lit pas les icônes du lanceur, ne capture pas l'écran et n'utilise aucun service d'accessibilité.

## Overlay Android

L'overlay repose uniquement sur l'API officielle `TYPE_APPLICATION_OVERLAY` et la permission `SYSTEM_ALERT_WINDOW`.

- L'utilisateur ouvre lui-même le réglage Android.
- L'animation principale est non tactile et ne bloque pas les autres applications.
- Un petit bouton tactile `ARRÊTER` est affiché séparément.
- Le service de premier plan est temporaire et `START_NOT_STICKY`.
- Toutes les vues sont retirées dans `onDestroy()`.
- Sans permission, l'animation reste disponible dans l'application.

## Partage et liens

Les liens actuels utilisent :

```text
https://kevinlabens-del.github.io/CREATIX-MAN/man/{id}
```

Le site affiche l'animation reçue, un bouton vers l'application et un bouton vers la source officielle d'installation. Il ne lance jamais un téléchargement ou une installation automatique.

Le domaine GitHub Pages sert de fallback Web et de Deep Link non vérifié. Le Manifest prépare aussi le futur domaine vérifié `creatix-man.app`. La procédure de mise en production et le fichier `assetlinks.json` sont documentés dans [docs/app-links.md](docs/app-links.md).

Un lien reçu ouvre toujours un écran de confirmation. Il ne déclenche jamais l'overlay tout seul.

## Catalogue distant

La source distante officielle est la version `main` de `catalog/animations.json`. L'application vérifie au lancement si la dernière tentative date de plus de 24 heures ; une vérification manuelle est aussi disponible dans les paramètres.

Le catalogue distant est limité à 512 Kio, HTTPS uniquement et au dépôt officiel. Il est validé intégralement avant remplacement atomique du cache. Si le réseau ou la validation échoue, le catalogue local reste utilisable.

## Tests et qualité

Les commandes principales sont :

```bash
./gradlew :engine:test
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

La CI les exécute à chaque push et pull request. Les tests couvrent notamment la timeline, le multiacteur, l'arrêt du moteur, la validation des liens et la génération des URLs de partage.

## Release et signature

Le dépôt ne contient aucune clé privée. Pour produire un APK signé depuis une GitHub Release, définir les secrets suivants :

- `ANDROID_KEYSTORE_BASE64` ;
- `ANDROID_KEYSTORE_PASSWORD` ;
- `ANDROID_KEY_ALIAS` ;
- `ANDROID_KEY_PASSWORD`.

Créer ensuite une GitHub Release portant un tag comme `v0.2.0`. Le workflow `release.yml` compile l'APK et l'AAB signés puis les joint à la release. Conserver la même clé pendant toute la vie de l'application : Android refuse une mise à jour signée avec une autre clé.

## Sécurité

CREATIX'MAN ne doit jamais :

- intercepter une saisie ou imiter un formulaire d'identification ;
- lire, modifier ou supprimer les fichiers personnels ;
- se relancer en secret ou contourner une permission ;
- télécharger et exécuter du code arbitraire ;
- bloquer durablement l'écran ;
- installer silencieusement une application.

Consulter [SECURITY.md](SECURITY.md) pour signaler un problème.

## Contribution

Les contributions sont bienvenues si elles respectent l'identité rétro et les limites de sécurité. Lire [CONTRIBUTING.md](CONTRIBUTING.md) avant d'ouvrir une pull request.

## Licence

Code distribué sous licence Apache 2.0. L'identité visuelle et le nom CREATIX'MAN restent associés au projet CR3@TIX.

**CR3@TIX — De l'imagination à la conception.**
