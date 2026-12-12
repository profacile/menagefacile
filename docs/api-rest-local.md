# MénageFacile — API REST et démonstration locale

## Démarrage

Prérequis : Git, JDK 25 (`JAVA_HOME` défini), PowerShell 7 pour `-MaskInput`. Le wrapper fournit Maven.

```powershell
.\mvnw.cmd clean install
$env:MENAGEFACILE_DEMO_PASSWORD = Read-Host 'Choisir un mot de passe local (12 a 72 octets)' -MaskInput
& "$env:JAVA_HOME\bin\java.exe" -jar bootstrap/target/menagefacile-bootstrap-0.1.0-SNAPSHOT.jar --spring.profiles.active=local
```

Le serveur écoute sur `127.0.0.1:8080`. Le profil local crée ces comptes fictifs, avec le même mot de passe choisi au démarrage, stocké en BCrypt :

| Email | Rôle |
|---|---|
| admin@example.invalid | ADMINISTRATEUR |
| client@example.invalid | CLIENT |
| aide@example.invalid | AIDE_DOMICILE, compte VALIDEE |

Le catalogue contient `Menage fictif` (minimum 2 heures), proposé par l'aide, avec une zone `1000` et des disponibilités chaque jour de 00:00 à 23:59. Les adresses/réservations restent à créer via l'API. Les nouveaux services créés dans le catalogue ne sont pas automatiquement proposés par l'aide de démonstration.

Dans un second terminal, choisir le même mot de passe, puis se connecter :

```powershell
$env:MENAGEFACILE_DEMO_PASSWORD = Read-Host 'Le meme mot de passe local' -MaskInput
$body = @{email='client@example.invalid';motDePasse=$env:MENAGEFACILE_DEMO_PASSWORD} | ConvertTo-Json
$connexion = Invoke-RestMethod http://localhost:8080/api/auth/login -Method Post -ContentType 'application/json' -Body $body
$headers = @{Authorization="Bearer $($connexion.accessToken)"}
Invoke-RestMethod http://localhost:8080/api/mon-compte -Headers $headers
```

Changer l'email pour obtenir le jeton de l'aide ou de l'administrateur. La réponse contient `accessToken`, `tokenType: Bearer`, `expiresIn: 900`. Le JWT HS256 vérifie signature, issuer, audience, expiration et subject (email) ; les services relisent les comptes en base pour les droits. Le corps du login ne permet pas de choisir son rôle. Aucun jeton ni mot de passe ne doit être committé.

## Chiffrement et profils

En local, une clé AES de 32 octets est générée en mémoire, distincte de la clé JWT. L'adaptateur AES-GCM existant est utilisé : nonce aléatoire à chaque écriture et contrôle d'intégrité au déchiffrement. Le profil utilise une base H2 éphémère : les données et les deux clés sont perdues au redémarrage, les anciens jetons cessent de fonctionner. Il n'y a pas de clé de démonstration fixe dans Git.

Hors du profil local, aucun login, compte fictif ou clé aléatoire de secours n'est activé. `JWT_ISSUER_URI` reste requis pour l'émetteur externe et `MENAGEFACILE_ACCES_CLE_BASE64` doit fournir la clé persistante de chiffrement. Le profil local est réservé à la démonstration éphémère ; il ne réutilise pas cette clé externe.

## Routes livrées

| Routes | Acteur |
|---|---|
| GET /api/services | Public |
| POST /api/services | Administrateur |
| GET /api/mon-compte ; GET /api/mon-profil | Compte connecté ; profil client uniquement |
| GET /api/adresses ; POST /api/adresses ; PATCH /api/adresses/{id} | Client propriétaire, jamais de consignes dans les réponses |
| GET /api/reservations ; POST /api/reservations ; GET /api/mes-prestations | Client propriétaire |
| GET /api/aides?serviceId=...&codePostal=1000 | Compte connecté |
| GET /api/mon-planning?debut=...&fin=... | Aide connectée, ses seules prestations |
| GET /api/mes-zones ; POST /api/mes-zones ; PUT /api/mes-disponibilites | Aide connectée |
| POST /api/mes-indisponibilites | Aide connectée ; alertes persistées sans effacer le planning |
| POST /api/aides/{id}/validation ; GET /api/alertes-planning | Administrateur |
| POST /api/prestations/{id}/affectation | Administrateur, corps `{"aideId":...}` |
| POST /api/prestations/{id}/acceptation ; POST /api/prestations/{id}/refus | Aide affectée et validée |
| POST /api/prestations/{id}/debut ; POST /api/prestations/{id}/fin | Aide affectée, jour du passage |
| POST /api/prestations/{id}/annulation ; POST /api/prestations/{id}/evaluation | Client propriétaire |
| GET /api/prestations/{id}/consignes | Aide affectée et validée, jour J, PLANIFIEE ou EN_COURS ; `Cache-Control: no-store` |

Toutes les créations retournent 201 et la Location de leur collection. Lectures/modifications/actions : 200. Erreurs : 400 saisie, 401 jeton absent/invalide, 403 acteur/propriétaire interdit, 404 ressource absente, 409 conflit métier. Les contrôleurs injectent des interfaces de services et des mappers, sans repositories ; DTO/mappers dans `rest`, services et repositories dans `domain`.

Pour remplacer les disponibilités : `{"plages":[{"jour":"LUNDI","heureDebut":"09:00","heureFin":"17:00"}]}`. Une liste absente ou contenant une plage invalide est refusée ; une liste vide retire les plages si cela ne rend pas un passage engagé incompatible.

Pour le PATCH d'une adresse, null/absent signifie inchangé. Les primitives facultatives sont transmises séparément au service, donc un champ absent ne devient pas 0/false. La saisie des consignes est chiffrée dans le service ; les listes et réponses d'adresses ne les retournent jamais.

## Parcours de démonstration

Utiliser `api-rest-local.http`, avec un environnement HTTP privé pour le mot de passe et les jetons :

1. Se connecter avec les trois comptes, noter le serviceId et l'aideId.
2. Client : créer une adresse au code postal 1000, puis une réservation d'au moins deux heures, future et terminant dans la même journée.
3. Client : GET mes-prestations pour obtenir l'id du passage. Administrateur : affecter l'aide.
4. Aide : accepter. Consulter le planning. Les consignes ne sont lisibles que le jour prévu.
5. Le jour J, aide : pointer le début puis la fin. Client : évaluer la prestation réalisée (note 1 à 5, une seule fois).

Pour tester le pointage immédiatement, choisir un créneau futur **aujourd'hui** s'il reste au moins deux heures avant minuit ; sinon réserver pour le lendemain. Aucune route ne permet de contourner la garde du jour ni de fournir l'heure réelle dans le JSON.

Le refus remet la prestation DEMANDEE sans aide et crée une alerte. L'annulation conserve l'historique et est marquée tardive si strictement moins de 48 heures avant. Une préférence `memeAide` ne vaut pas affectation automatique ; les occurrences hebdomadaires ou toutes les deux semaines sont générées sur trois mois, borne exclusive.

## Tests

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd -pl bootstrap -am test '-Dtest=MenageFacileApiTest,ServicesParcoursTest,ChiffrementAccesTest,LoginAbsentHorsLocalTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

Les tests HTTP obtiennent de vrais jetons via le login, utilisent H2, gardent OSIV désactivé et ne sont pas entourés d'une transaction de test. Une horloge injectée contrôle le jour et avance entre les pointages sans modifier les prestations en base pour contourner les règles. À l'exécution normale, l'horloge est celle du système. Les tests existants de concurrence et d'intégrité AES-GCM restent actifs.

Les rappels e-mail et le minuteur d'alerte après 24 h restent des intégrations distinctes ; cette PR ne simule pas leur envoi. Le stockage durable et les migrations restent à configurer avant déploiement.
