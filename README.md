# Sécurisation des mots passes

Dépôt pour le TP4 de sécurité des applications.

## Exercice 1 – analyse du point de départ

1) Le mot de passe est codé en dur dans `PlainCheck` et manipulé en clair. Cette approche expose directement le secret lors d’une simple décompilation ou analyse mémoire. Une correction implique de sortir le secret du code et de travailler sur un dérivé (hachage salé), ce qui dépasse quelques lignes.

2) Le pipeline GitLab lance la compilation, les tests et l’analyse des secrets. La détection de secrets passe, mais l’étape `testing` échoue parce que `HashCheckTest` n’obtient pas encore le hash attendu.

## Exercice 2 – passage au hachage

1) La comparaison ne porte plus sur les mots de passe en clair mais sur leurs empreintes. On recalcule le hash du mot de passe candidat et on l’oppose au hash stocké : une différence minime dans la chaîne d’entrée produit un digest totalement différent, ce qui impose un passage systématique par la fonction de hachage avant toute comparaison.

2) Le mot de passe reste toutefois codé en dur (en clair ou en version hachée). Un attaquant peut récupérer cette valeur dans le binaire et lancer un dictionnaire ou renvoyer directement l’empreinte pré-calculée. Le hachage ne résout donc pas ce problème de secret statique ; il faut extraire le secret du code source et recourir à un magasin sécurisé, idéalement avec sel ou facteur externe.

3) Le code reste contournable par héritage : une sous-classe peut surcharger `checkPassword()` pour renvoyer systématiquement `true`, neutralisant la vérification. Pour éviter cela, il faut sceller l’API côté serveur (classes ou méthodes `final`, instanciation contrôlée, ou vérifications côté service) afin qu’une implémentation malveillante ne puisse pas remplacer celle attendue.

