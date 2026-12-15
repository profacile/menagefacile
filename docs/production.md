# Backend menagefacile : préparation et exploitation

## Deux environnements séparés

Le profil `local` reste une démonstration. Démarrer en préproduction avec `prod` uniquement.
Le profil `prod` refuse H2, les DDL destructifs, le mélange avec `local`, les origines CORS génériques
et les paramètres obligatoires absents. Aucune donnée fictive n'est insérée en production.
PostgreSQL doit être une base vide dédiée au premier démarrage, avec un utilisateur dédié.
Flyway applique V1 puis Hibernate valide le mapping. Une base existante doit être examinée
et migrée explicitement : ne pas activer automatiquement baseline, clean, create ou update.

## Configuration et démarrage

Copier les noms de variables de `.env.example` dans le gestionnaire de secrets du déploiement.
Un fichier `.env` n'est pas chargé automatiquement par Java : exporter les variables ou les injecter
avec l'orchestrateur. Aucune valeur réelle ne doit être committée.

```powershell
.\mvnw.cmd clean verify
java -jar bootstrap/target/menagefacile-bootstrap-0.1.0-SNAPSHOT.jar --spring.profiles.active=prod
```

Le Dockerfile construit une image Java 25 et lance l'application avec un utilisateur non-root.
Exécuter les tests avant de construire l'image ; l'étape Docker de packaging ne les relance pas.
Construire une image versionnée par SHA, la tester en préproduction et conserver la précédente.
Les tags d'images doivent être verrouillés par digest dans le déploiement réel.

## Identité et comptes réels

Le login local n'est jamais exposé en production. Configurer un fournisseur OIDC réel,
une URL HTTPS issuer/JWKS et une audience dédiée. Le jeton d'accès signé RS256 doit contenir
`sub`, `exp`, `aud`, `email` et `email_verified=true`. L'identité utilisée par les services est
l'email vérifié ; les rôles et propriétés sont déterminés par les profils de la base métier,
pas par un rôle ADMIN arbitraire dans le JSON ou le token.
Créer dans l'IdP les comptes et provisionner les profils métier correspondants dans la base
avec une procédure d'administration contrôlée. La création/suspension des comptes,
la récupération de mot de passe et les sessions sont gérées par cet IdP.
Tester la correspondance des profils avant l'ouverture au public.

## Réseau et surveillance

Terminer HTTPS au reverse proxy et isoler PostgreSQL sur un réseau privé. L'application ne
fait pas confiance aux en-têtes Forwarded/X-Forwarded-For fournis par un client.
Le proxy doit limiter les requêtes et la taille des corps, configurer les délais et rediriger HTTP vers HTTPS.
La limite applicative est bornée en mémoire, par IP réseau observée : 10 logins/minute,
600 autres requêtes API/minute. Elle n'est pas distribuée ; derrière un proxy non transparent,
tous les clients peuvent partager la même limite. Ajuster et compléter au proxy après mesure.
Les appels OPTIONS CORS sont traités séparément ; aucune origine `*` ni cookie d'auth n'est autorisé.

`GET /actuator/health/liveness` vérifie la vie du processus ; `/actuator/health/readiness`
inclut PostgreSQL. Seul l'état global est exposé, pas les détails ni les variables d'environnement.
Faire superviser ces routes et les erreurs 5xx/429 ; ne jamais journaliser mots de passe ou JWT.
L'arrêt est gracieux (30 s) : laisser le proxy retirer l'instance avant de la terminer.

## Sauvegarde et retour arrière

Configurer hors application une sauvegarde PostgreSQL chiffrée, une rétention et une restauration
régulièrement testée sur une base isolée. Conserver séparément les secrets nécessaires au déchiffrement.
Avant migration, sauvegarder et tester V1/suivantes en préproduction. Une restauration de DB
nécessite un plan explicite et peut perdre les écritures postérieures à la sauvegarde.
Privilégier des migrations compatibles avec la version précédente pour permettre le retour d'image.

## Tests PostgreSQL

Les tests métier/HTTP locaux restent disponibles. La CI ajoute un PostgreSQL 17 jetable.
`ProductionPostgresTest` démarre le vrai profil prod, applique les migrations, valide les entités,
vérifie commit/rollback, readiness et CORS. Il est ignoré sans `POSTGRES_TEST_URL`.
Ne jamais désigner une base de production avec cette variable : le test crée une table de vérification.
Le décodeur JWT est doublé dans ce test d'infrastructure ; les contrôles de tokens ont des tests séparés.

```powershell
$env:POSTGRES_TEST_URL="jdbc:postgresql://localhost:5432/base_test_dediee"
$env:POSTGRES_TEST_USER="postgres"
$env:POSTGRES_TEST_PASSWORD="mot-de-passe-de-test"
.\mvnw.cmd -pl bootstrap -am test '-Dtest=Production*Test,LimitationRequetesTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

## Validation avant ouverture

Valider avec le responsable métier le périmètre et les parcours, les accès par rôle, les profils réels,
la conservation des données, les sauvegardes, la charge et la supervision sur l'hébergement cible.
L'ajout de cette configuration ne vaut pas validation d'un déploiement réel.

Pour MénageFacile, fournir `MENAGEFACILE_ACCES_CLE_BASE64` : 32 octets aléatoires encodés en Base64,
distincts de la clé JWT, conservés dans le gestionnaire de secrets et dans le plan de restauration.
Le démarrage prod refuse une clé invalide. Ne pas remplacer cette clé sans migration des
consignes existantes : leur chiffrement actuel v1 ne gère pas plusieurs clés simultanées.
