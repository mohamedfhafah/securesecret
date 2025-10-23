# Sécurisation des mots passes

Dépôt pour le TP4 de sécurité des applications.

## Exercice 1 – analyse du point de départ

1) Le programme stocke le secret en clair dans le code (`PlainCheck("mypassword")`) et le compare directement. Toute personne capable de décompiler ou d’accéder à la mémoire retrouve immédiatement le mot de passe. On ne peut pas corriger ce problème en quelques lignes : il faut retirer le secret du binaire (stockage externe sûr, variables d’environnement, coffre) et utiliser une comparaison sur un dérivé sécurisé du secret (hachage salé, par exemple).

2) 