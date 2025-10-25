# Sécurisation des mots passes

Dépôt pour le TP4 de sécurité des applications.

## Exercice 1 – analyse du point de départ

1) Le mot de passe est codé en dur dans `PlainCheck` et manipulé en clair. Cette approche expose directement le secret lors d’une simple décompilation ou analyse mémoire. Une correction implique de sortir le secret du code et de travailler sur un dérivé (hachage salé), ce qui dépasse quelques lignes.

2) Le pipeline GitLab lance la compilation, les tests et l’analyse des secrets. La détection de secrets passe, mais l’étape `testing` échoue parce que `HashCheckTest` n’obtient pas encore le hash attendu.

## Exercice 2 – passage au hachage

1) La comparaison ne porte plus sur les mots de passe en clair mais sur leurs empreintes. On recalcule le hash du mot de passe candidat et on l’oppose au hash stocké : une différence minime dans la chaîne d’entrée produit un digest totalement différent, ce qui impose un passage systématique par la fonction de hachage avant toute comparaison.

2) Le mot de passe reste toutefois codé en dur (en clair ou en version hachée). Un attaquant peut récupérer cette valeur dans le binaire et lancer un dictionnaire ou renvoyer directement l’empreinte pré-calculée. Le hachage ne résout donc pas ce problème de secret statique ; il faut extraire le secret du code source et recourir à un magasin sécurisé, idéalement avec sel ou facteur externe.

3) Le code reste contournable par héritage : une sous-classe peut surcharger `checkPassword()` pour renvoyer systématiquement `true`, neutralisant la vérification. Pour éviter cela, il faut sceller l’API côté serveur (classes ou méthodes `final`, instanciation contrôlée, ou vérifications côté service) afin qu’une implémentation malveillante ne puisse pas remplacer celle attendue.

## Exercice 3 – stockage dans un fichier

1) On peut stocker le hachage en l'encodant en Base64 puis en le sauvegardant dans le fichier `Properties`, par exemple avec une entrée `passwordHash=<hash>`. À la lecture, il suffit de décoder la valeur avec `Base64.getDecoder()` et de la passer à `HashCheck` en indiquant `base64=true`, ce qui permet de vérifier un mot de passe sans jamais manipuler le secret en clair.

2) Le fichier reste un point faible : une copie donne accès au hash (donc à un bruteforce hors ligne) et il peut être modifié pour imposer un mot de passe arbitraire. On réduit partiellement le risque en protégeant le fichier (droits d'accès stricts, chiffrement au repos, hachage salé stocké séparément) et en limitant la durée de vie/rotation du secret, mais la vraie solution reste d'utiliser un coffre dédié.

3) Un fichier d’exemple `sample-password.properties` contient `passwordHash=hiPzaSJi6xZwX7N5QtsPMMEcOFJH01wgqJzvtmoi3UQn2lzhW+bykTpLwXSJJ9/L/dgwSZ20Wjdx+y94QB0Hsg==`. Il permet de valider le flux complet : le mot de passe correct affiche « Password OK », toute autre valeur échoue.

   Exemple d’exécution :
   ```console
   $ cd securesecret/src/main/java/fr/univ_amu/fr/formation/m1info/secapp \
       && java Main.java "mot de passe" ../../../../sample-password.properties
   Checking password from file (hash)
   Password OK
   ```
   ```console
   $ cd securesecret/src/main/java/fr/univ_amu/fr/formation/m1info/secapp \
       && java Main.java "mot de pas" ../../../../sample-password.properties
   Checking password from file (hash)
   Password NOT OK
   ```

## Exercice 4 – service de stockage

1) Les tokens doivent toujours avoir une durée de vie : un jeton perpétuel reste valable même après compromission. En fixant une TTL, on force la rotation régulière et on limite la fenêtre pendant laquelle un attaquant peut l’exploiter.

2) Pour récupérer le hash depuis Vault avec la librairie `vault-java-driver`, on instancie un `VaultConfig` alimenté par `VAULT_ADDR` et `VAULT_TOKEN`, puis on crée un client (`Vault.create(config)`). La lecture du secret se fait via `vault.logical().read("secret/data/tp")` (KV v2) et l’on extrait la clé `passwordHash`, transmise ensuite à `HashCheck`.

3) Si le token est commité, GitLab Secret Detection le détecte et le pipeline échoue : la fuite est considérée critique. Il faut donc stocker le jeton hors dépôt (Vault, variables protégées GitLab) et ne l’injecter qu’au runtime via les variables d’environnement.

4) Les variables CI/CD de GitLab offrent un stockage chiffré côté GitLab, mais restent liées au pipeline et ne gèrent pas la rotation ou les politiques fines de Vault. On peut s’y reposer pour des secrets “build-only” (jetons éphémères, configs non partagées), mais dès que plusieurs services doivent consommer ou qu’une rotation dynamique est nécessaire, Vault devient indispensable.

5) Pour sécuriser Vault, il reste à activer TLS, définir des politiques minimales par rôle, activer l’audit logging, gérer la rotation/revocation automatique des tokens et limiter l’accès réseau (firewall, authentification forte). Sans ces mesures, Vault devient un SPOF sensible.

L’application expose la commande `java Main "<mot de passe>" --vault secret/data/tp [clé]`; avant l’exécution, exporter `VAULT_ADDR` et `VAULT_TOKEN` fournis par Vault (mode dev). Par défaut la clé attendue est `passwordHash`.
