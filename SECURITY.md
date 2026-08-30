# Politique de sécurité

CREATIX'MAN est un projet humoristique, jamais un outil de nuisance.

## Signaler un problème

Ne publiez pas de preuve d'exploitation contenant des données privées. Utilisez la fonction privée de signalement de vulnérabilité GitHub si elle est activée ; sinon, ouvrez une issue sans détail exploitable pour demander un canal privé.

Indiquez la version, la version Android, le modèle d'appareil, les étapes de reproduction et l'impact observé.

## Périmètre prioritaire

- overlay impossible à arrêter ;
- vue qui intercepte les touches hors bouton d'arrêt ;
- Deep Link qui lance une animation sans confirmation ;
- catalogue acceptant une action ou ressource non autorisée ;
- exposition de données, journaux sensibles ou clé de signature ;
- comportement de service caché ou persistant.

Les clés de signature, jetons et mots de passe ne doivent jamais être commités.
