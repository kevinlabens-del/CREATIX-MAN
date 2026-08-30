# Format du catalogue

Le catalogue officiel se trouve dans `catalog/animations.json`.

## Racine

- `schemaVersion` : version du schéma, actuellement `1` ;
- `catalogVersion` : entier croissant à chaque publication ;
- `generatedAt` : information documentaire ISO 8601 ;
- `animations` : une à cent animations.

## Animation

Champs requis :

- `id` : minuscules, chiffres et tirets, 48 caractères maximum ;
- `name` : 2 à 64 caractères ;
- `version` : entier positif ;
- `description` : 2 à 240 caractères ;
- `category` : 2 à 40 caractères ;
- `available` : disponibilité ;
- `minAppVersion` : `versionCode` Android minimal ;
- `accentColor` : `#RRGGBB` ou `#AARRGGBB` ;
- `tracks` : une à quatre pistes ;
- `sceneEffects` : jusqu'à 16 effets visuels facultatifs avec `effect`, `startMs`, `durationMs`, `intensity` et `color`.

Une piste possède un `actorId` et jusqu'à 64 actions. Une animation dure obligatoirement entre 30 secondes et deux minutes et reste limitée à 128 actions.

## Actions autorisées

| Type | Rôle | Champs principaux |
|---|---|---|
| `spawn` | Fait apparaître un acteur | `x`, `y`, `scale`, `color` |
| `delay` | Attend | `durationMs` |
| `look` | Regarde à gauche et à droite | `durationMs` |
| `move` | Interpole la position | `toX`, `toY`, `durationMs`, `pose`, `easing` |
| `pose` | Maintient une pose | `pose`, `durationMs` |
| `transform` | Anime rotation, échelle ou alpha | `rotation`, `scale`, `alpha`, `durationMs` |
| `effect` | Active un effet contrôlé | `effect`, `durationMs`, `intensity` |
| `sound` | Déclenche un son embarqué autorisé | `cue` |
| `despawn` | Fait sortir et disparaître | `toX`, `toY`, `durationMs`, `easing` |

Positions normalisées : `-0.25` à `1.25`. Une durée d'action ne peut dépasser 60 secondes.

Poses v0.2 : `IDLE`, `WALK`, `RUN`, `LOOK_AROUND`, `FALL`, `GET_UP`, `WAVE`, `CLIMB`, `USE_OBJECT`, `JUMP`, `HANG`, `PUSH`, `PANIC`, `DANCE`, `POINT`, `CROUCH`, `SLIDE`, `KICK`.

Effets v0.2 : `PIXEL_BURST`, `RETRO_WINDOW`, `SCREEN_GLITCH`, `ROPE`, `IMPACT`, `ICON_GRID`, `SPEED_LINES`, `PORTAL`, `CONFETTI`, `LIGHTNING`, `SPOTLIGHT`, `LASER_GRID`.

Sons v0.2 : `hello`, `impact`, `retro_error`, `pixel`, `pop`, `rope`, `jump`, `zap`, `victory`.

## Publication sûre

1. Modifier le catalogue.
2. Augmenter `catalogVersion` et la version de l'animation modifiée.
3. Exécuter les tests et compiler l'application.
4. Vérifier le rendu en aperçu puis sur un appareil avec overlay.
5. Fusionner sur `main`.

Le moteur refuse les types inconnus. Ne jamais ajouter d'URL de DEX, APK, script ou classe dans ce format.
