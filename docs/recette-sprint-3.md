# Recette du sprint 3 — MénageFacile

Ticket PFD-101. Recette faite le 17 décembre 2026.
Branche `feature/PFD-101-yvan-api`, partie de `develop` à jour.
Java 25, Spring Boot 4.1.2, profil `local`, base H2, serveur sur `127.0.0.1:8080`.

## Tests automatisés

J'ai lancé `.\mvnw.cmd verify` à la racine du dépôt. Résultat : BUILD SUCCESS.

- `menagefacile-domain` : 62 tests
- `menagefacile-rest` : 11 tests
- `menagefacile-bootstrap` : 30 tests

Soit 103 tests, aucun échec, aucune erreur.

## Comptes utilisés

Le profil `local` crée trois comptes fictifs avec le même mot de passe,
saisi au démarrage et jamais écrit dans le dépôt :

- `admin@example.invalid` : administrateur
- `client@example.invalid` : client
- `aide@example.invalid` : aide à domicile, compte déjà validé

Le catalogue contient un service `Menage fictif`, 20,00 de tarif indicatif,
durée minimale 2 heures. Le domaine `.invalid` n'existe pas, donc aucune
adresse réelle n'est utilisée.

## Parcours que j'ai exécuté

J'ai démarré l'application, puis j'ai enchaîné les appels dans un second terminal.

1. Connexion des trois comptes. J'obtiens trois jetons JWT.
2. `GET /api/mon-compte` avec le jeton de l'aide : id 3. La réponse contient
   l'email, le téléphone et le rôle, mais pas de mot de passe ni de hash.
3. `GET /api/services` sans authentification : le catalogue répond, serviceId 1.
4. Le client crée une adresse code postal 1000. La réponse ne contient pas
   les consignes d'accès, alors que je les ai bien envoyées dans la requête.
5. Le client réserve 2 heures le 17 décembre à 21:00. reservationId 1.
6. `GET /api/mes-prestations` : une prestation a été générée toute seule,
   statut DEMANDEE, prestationId 1.
7. L'administrateur affecte l'aide (aideId 3) à la prestation.
8. L'aide accepte. Le statut passe à PLANIFIEE.
9. L'aide affectée lit les consignes d'accès. Elles s'affichent parce que
   c'est le jour prévu.
10. L'aide pointe le début. Statut EN_COURS, heureDebutReelle remplie
    par le serveur : 2026-12-17T20:05:41.241047.
11. L'aide pointe la fin. Statut REALISEE, heureFinReelle : 20:05:41.294429.
    La fin est bien après le début.
12. Le client évalue la prestation : note 5, commentaire fictif.
13. L'administrateur consulte `GET /api/alertes-planning`.

Le cycle complet est donc : DEMANDEE, puis PLANIFIEE, puis EN_COURS, puis REALISEE.

## Refus que j'ai vérifiés

J'ai aussi testé deux cas où l'API doit refuser :

- Un client qui appelle `POST /api/services`, réservé à l'administrateur :
  réponse **403**.
- Un appel de `GET /api/mon-compte` sans jeton : réponse **401**.

Dans les deux cas rien n'a été créé ni modifié en base.

## Règles métier que j'ai testées

J'ai ensuite vérifié les règles de gestion elles-mêmes, pas seulement
les droits d'accès. Les quatre cas ci-dessous ont été exécutés le 17 décembre
au soir, sur la même application.

| Règle | Ce que j'ai envoyé | Réponse |
|---|---|---|
| Durée minimale du service | une réservation de 1 h alors que le service exige 2 h | **400** |
| Note comprise entre 1 et 5 | une évaluation avec la note 6 | **400** |
| Évaluation après réalisation seulement | une note 5 sur une prestation encore DEMANDEE | **409** |
| Annulation tardive | annulation d'une prestation prévue le lendemain | acceptée, `annulationTardive` passe à `true` |

Ces tests montrent que l'API distingue bien deux familles de refus :
**400** quand la donnée envoyée est invalide, **409** quand la donnée est
correcte mais que l'action est impossible dans l'état courant de la prestation.

J'ai aussi observé qu'une réservation ponctuelle valide génère exactement
une prestation, au statut DEMANDEE.

Ces règles correspondent aux critères d'acceptation du ticket PFD-91.
Elles étaient déjà implémentées dans `develop` ; je les ai vérifiées,
pas écrites.

## Règles du profil client et des logements

Les critères du ticket PFD-90 portent sur les adresses. Je les ai testés
dans la foulée, toujours sur la même application.

| Règle | Ce que j'ai envoyé | Réponse |
|---|---|---|
| Surface et pièces positives | une adresse avec `surfaceM2` à -10 | **400** |
| Type de logement valide | `typeLogement` à CHATEAU, hors de l'énumération | **400** |
| PATCH conserve les champs absents | une modification de la ville seule | ville changée, surface et pièces inchangées |

J'ai ensuite appelé `GET /api/adresses`. Deux observations :

- La liste ne contient **qu'une seule adresse**, celle créée pendant le parcours.
  Les deux tentatives refusées n'ont rien laissé en base : les refus ne créent
  pas d'enregistrement partiel.
- Aucun champ `consignesAcces` n'apparaît dans la liste, alors que j'en avais
  bien envoyé une à la création. Elle est stockée chiffrée et n'est jamais
  renvoyée dans une liste générale.

Un détail qui m'a servi de contre-épreuve : la première tentative de ce test
a répondu **401** parce que mon jeton avait expiré. Après reconnexion, la même
requête a répondu **400**. Le serveur vérifie donc l'authentification avant de
regarder le contenu de la requête.

Ces règles correspondent aux critères d'acceptation du ticket PFD-90.

## Ce que ça démontre

- Les contrôleurs et les mappers ne touchent jamais aux repositories ni à
  l'EntityManager. C'est vérifié automatiquement par `ArchitectureRestTest`,
  qui lit le bytecode compilé.
- Les DTO de réponse sont des records, et aucun de leurs champs ne s'appelle
  motDePasse, password, cheminChiffre ou consignesAcces. C'est vérifié par
  le même test.
- Les consignes d'accès sont chiffrées, absentes de la réponse de création
  d'adresse, et lisibles uniquement par l'aide affectée le jour prévu.
- Les règles de gestion sont appliquées côté serveur, et les refus laissent
  les données cohérentes.
- Toutes les données du parcours sont fictives.

## Comment refaire la recette

```powershell
.\mvnw.cmd clean install
$env:MENAGEFACILE_DEMO_PASSWORD = Read-Host 'Mot de passe local' -MaskInput
& "$env:JAVA_HOME\bin\java.exe" -jar bootstrap/target/menagefacile-bootstrap-0.1.0-SNAPSHOT.jar --spring.profiles.active=local
```

Puis dans un autre terminal, rejouer les appels avec `docs/api-rest-local.http`
(client HTTP d'IntelliJ Ultimate ou extension REST Client de VS Code).

Attention : pour pouvoir pointer le début et la fin le jour même, il faut
choisir un créneau qui laisse encore deux heures avant minuit.

## Remarque sur le périmètre

Les tickets PFD-92, PFD-93 et PFD-101 indiquent tous que `develop` est encore
le squelette. Ce n'était plus le cas au moment où j'ai commencé : la correction
du sprint 3 (PR #9, PFD-90) fusionnée le 16 décembre livre déjà les services,
les DTO, les mappers et les contrôleurs de PFD-92 et PFD-93. Je n'ai donc pas
réécrit ce code, pour ne pas entrer en conflit avec du travail déjà relu
et fusionné, et j'ai concentré mon travail sur la recette.