# Deep Links et Android App Links

## Liens actuels (depuis la v0.1)

La v0.1 partage des URLs GitHub Pages :

```text
https://kevinlabens-del.github.io/CREATIX-MAN/man/{id}
```

Ce domaine est partagé par plusieurs dépôts et son fichier `/.well-known/assetlinks.json` ne peut pas être publié depuis le sous-chemin du projet. Il sert donc de fallback Web et de Deep Link non vérifié. La page propose aussi `creatixman://man/{id}` pour ouvrir explicitement l'application.

## Passage au domaine vérifié

Le Manifest prépare :

```text
https://creatix-man.app/man/{id}
```

Pour l'activer :

1. Configurer le domaine officiel pour servir le contenu de `web/` en HTTPS.
2. Récupérer l'empreinte SHA-256 du certificat de production.
3. Remplacer les valeurs du modèle `assetlinks.template.json`.
4. Publier le résultat à `https://creatix-man.app/.well-known/assetlinks.json` avec le type `application/json` et sans redirection.
5. Tester avec `adb shell pm verify-app-links --re-verify com.creatix.man`.
6. Vérifier avec `adb shell pm get-app-links com.creatix.man`.

L'empreinte de debug ne doit pas remplacer l'empreinte de production dans le site public.

## Installation

Tant que Google Play n'est pas disponible, la page pointe vers la dernière GitHub Release officielle. Lors de la publication Play, remplacer ce lien par la fiche Play sans automatiser l'installation.
