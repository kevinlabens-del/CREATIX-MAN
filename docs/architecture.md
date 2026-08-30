# Architecture de CREATIX'MAN

## Principes

La v0.2.0 sépare le moteur déclaratif des API Android. Le moteur peut ainsi être testé sur la JVM et réutilisé par plusieurs rendus.

## Module `engine`

### Modèle

- `SketchDefinition` décrit un sketch complet.
- `ActorTrack` décrit la timeline séquentielle d'un personnage.
- `CreatixAction` est une liste fermée d'actions autorisées.
- `ActorState` contient position, direction, pose, rotation, échelle, alpha, couleur et phase de frame.
- `EngineFrame` rassemble les personnages et effets actifs à un instant donné.
- `SceneEffectCue` programme un décor visuel indépendant des personnages.

### Exécution

`TimelineEvaluator` est déterministe : un sketch et un temps donné produisent toujours la même frame. `CreatixManEngine` ajoute la boucle Coroutines, le framerate, les événements sonores, la fin et l'annulation.

Plusieurs `ActorTrack` sont évaluées au même instant. C'est le mécanisme utilisé par le sketch `versus`. Les effets de scène possèdent leur propre fenêtre temporelle et peuvent donc rester animés pendant les déplacements.

## Module `app`

### Données

`CatalogParser` convertit le JSON validé en modèles du moteur. `CatalogRepository` applique la stratégie local → cache validé → distant validé.

`SettingsRepository` conserve les préférences non sensibles dans Jetpack DataStore.

### Rendu

`CreatixRenderer` est l'interface de rendu. La v0.2.0 utilise `ProceduralStickmanRenderer`, qui dessine un stickman pixelisé sur Canvas sans bitmap et avec fond transparent.

La grille d'icônes est un décor fictif rendu par Canvas. Elle ne dépend ni d'une capture d'écran, ni de l'accessibilité, ni des données du lanceur Android.

Une future implémentation `SpriteSheetRenderer` pourra remplacer ce rendu sans modifier le moteur ou les catalogues.

### Interface

Jetpack Compose fournit la galerie, les confirmations de lien, les paramètres, l'écran À propos et l'aperçu. `MainViewModel` expose le catalogue et les paramètres par `StateFlow`.

### Overlay

`OverlayAnimationService` est un service de premier plan court. Il ajoute deux fenêtres :

1. une vue plein écran transparente et non tactile pour l'animation ;
2. un petit bouton tactile `ARRÊTER` qui appelle `stopSelf()`.

Cette séparation évite d'intercepter les interactions destinées aux autres applications.

### Liens

`DeepLinkParser` accepte uniquement trois formes : le fallback GitHub Pages, le futur domaine vérifié et le schéma de secours `creatixman://`. L'identifiant est validé avant navigation.

La réception mène à un écran d'information. Le service d'overlay ne peut être démarré qu'après une action locale explicite.
