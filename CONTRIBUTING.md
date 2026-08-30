# Contribuer

Merci de préserver les trois principes du projet : rétro, drôle et inoffensif.

## Avant une pull request

1. Créer une branche dédiée.
2. Garder les dépendances au strict nécessaire.
3. Ajouter ou adapter les tests.
4. Exécuter `./gradlew testDebugUnitTest lintDebug assembleDebug`.
5. Tester manuellement l'arrêt de l'overlay si cette partie change.
6. Décrire clairement le comportement visible et les limites de test.

Une nouvelle animation compatible doit privilégier `catalog/animations.json`. Une nouvelle primitive de moteur nécessite une mise à jour Android, des limites de validation et des tests.

Sont refusés : faux formulaires d'identification, blocage de l'appareil, interception de saisie, accès injustifié aux données, installation automatique ou chargement de code distant.
