# MénageFacile — Services corrigés et contrôleurs du sprint 3

## Parcours retenu

`JSON → @Valid Request DTO → Mapper REST → interface Service → ServiceImpl → Repository → base`

Retour : `entité chargée/sauvegardée → Mapper REST → Response DTO → JSON`.

Les entités, repositories et services appartiennent à **domain**. Les DTO, mappers, contrôleurs et erreurs HTTP appartiennent à **rest**. Le câblage Spring Boot, la sécurité JWT et les adaptateurs techniques sont dans **bootstrap**. Aucun DTO/command HTTP dans le domaine. Aucun EntityManager dans les services. Chaque implémentation reçoit ses repositories privés/final par constructeur.

Le mapper copie uniquement les champs de saisie autorisés. Les identifiants de relations sont passés séparément au service, qui charge les vraies références, contrôle l’acteur et fixe états/dates serveur. Il ne fait jamais un `save` aveugle de l’objet du JSON. Le contrôleur injecte une **interface** de service et le mapper, jamais un repository. Pour les actions simples (statut, note, code postal), il transmet des scalaires validés au service.

## Travail livré et travail à faire

Tous les contrats actuels de services sont implémentés. Les contrôleurs déjà présents sont conservés. Les dépendances HTTP/validation, la traduction des exceptions en 400/403/404/409 et le resource server JWT sont câblés. Le travail de développement restant du sprint consiste à brancher les **contrôleurs métier manquants**, puis écrire leurs tests HTTP avec succès, validation, absence de jeton, mauvais acteur et transitions interdites. Aucun contrôleur factice ne renvoie un succès artificiel.

Les routes ci-dessous sont le contrat proposé pour les contrôleurs **à écrire** ; elles ne sont pas toutes disponibles dès maintenant.

| Route | Service appelé | Acteur / réponse |
|---|---|---|
| GET /api/services ; POST /api/services | ServiceService.rechercher / creer | Public / administrateur |
| GET /api/mon-compte ; GET /api/mon-profil | UtilisateurService.consulterCompteConnecte / ClientService.consulterMonProfil | Compte connecté / client |
| GET /api/adresses ; POST /api/adresses ; PATCH /api/adresses/{id} | AdresseService.rechercherMesAdresses / creer / modifier | Client propriétaire, réponse sans consignes |
| GET /api/reservations ; POST /api/reservations | ReservationService.rechercherMesReservations / creer | Client, références serviceId/adresseId séparées |
| GET /api/mes-prestations | PrestationService.rechercherPourClient | Client propriétaire |
| GET /api/aides ; GET /api/mon-planning | AideDomicileService.rechercher / consulterMonPlanning | Compte connecté / aide concernée |
| GET /api/mes-zones ; POST /api/mes-zones | ZoneInterventionService.rechercherMesZones / ajouterMaZone | Aide connectée |
| PUT /api/mes-disponibilites | DisponibiliteService.remplacerMesPlages | Aide connectée, liste validée |
| POST /api/mes-indisponibilites | IndisponibiliteService.declarer | Aide connectée, alertes persistées |
| POST /api/aides/{id}/validation ; GET /api/alertes-planning | AdministrateurService.validerAide / rechercherAlertes | Administrateur |
| POST /api/prestations/{id}/affectation | PrestationService.affecter | Administrateur ; AffectationPrestationRequest.aideId |
| POST /api/prestations/{id}/acceptation ; POST /api/prestations/{id}/refus | PrestationService.accepter / refuser | Aide affectée et validée |
| POST /api/prestations/{id}/debut ; POST /api/prestations/{id}/fin | PrestationService.pointerDebut / pointerFin | Aide affectée, jour du passage |
| POST /api/prestations/{id}/annulation ; POST /api/prestations/{id}/evaluation | PrestationService.annuler / evaluer | Client propriétaire |
| GET /api/prestations/{id}/consignes | PrestationService.consulterConsignesAcces | Aide affectée, validée, jour J ; ConsignesResponse privée, Cache-Control: no-store |

## Règles et limites du parcours

Une réservation génère une prestation ponctuelle ou les occurrences des trois mois suivants (borne exclusive) : HEBDOMADAIRE = 1 semaine, BIMENSUELLE = 2 semaines selon UC1. Toutes commencent DEMANDEE et sans aide. La préférence `memeAide` est conservée ; le choix de l’aide demeure une affectation administrative explicite, sans acceptation automatique. Le service vérifie service proposé, zone, plages, absences et chevauchements lors de l’affectation puis de l’acceptation. Le refus remet la demande sans aide et crée une alerte administrative persistante ; l’absence génère aussi des alertes sans effacer le planning. La relève effective reste une décision administrative ; aucun envoi d’email automatique n’est simulé.

Les consignes sont chiffrées avec AES-GCM et une clé externe. Leur déchiffrement ne se fait qu’après le contrôle d’identité, d’affectation, de statut et du jour. Les réponses d’adresse n’incluent jamais les consignes. Pour tester une saisie de consignes, définir `MENAGEFACILE_ACCES_CLE_BASE64` avec une clé Base64 de 32 octets aléatoires et la conserver hors Git. Sans clé, l’écriture/lecture de consignes échoue explicitement ; aucune clé de secours n’est embarquée. Les tests génèrent leur propre clé éphémère. Le minuteur d’alerte après 24 h et les rappels e-mail de l’analyse complète restent des intégrations distinctes.

## Entrées et mappers

| DTO d’entrée | Mapper de ressource |
|---|---|
| `EditionAdresseRequest` | `AdresseMapper` |
| `PlageDisponibiliteRequest` | `DisponibiliteMapper` |
| `CreationIndisponibiliteRequest` | `IndisponibiliteMapper` |
| `CreationReservationRequest` | `ReservationMapper` |
| `CreationServiceRequest` | `ServiceMapper` |

`AlertePlanningMapper.toResponse` prépare les alertes pour le contrôleur administratif, sans sérialiser la prestation JPA.

Les Response DTO sont dans `rest.dto.response`, avec des champs scalaires et des identifiants de relations. Aucune entité JPA ni hash ne doit être sérialisé par un contrôleur. Les mappers ne chargent pas eux-mêmes les relations ; les requêtes des services chargent les collections nécessaires. Ne pas réactiver Open Session in View pour contourner un chargement manquant.

Pour PATCH, null signifie **inchangé**. Formation et Adresse ont des primitives JPA : utiliser `toModifications(request)` puis passer les wrappers facultatifs séparément à la signature du service (`dureeHeures`, ou `surfaceM2`, `nbPieces`, `animaux`). Leurs valeurs absentes ne doivent pas devenir 0/false. Les identifiants, rôles, mots de passe et propriétaires ne font pas partie des modifications publiques.

## Écrire un contrôleur

1. Déclarer `@RestController` et `@RequestMapping`, injecter le service par son interface et son mapper par constructeur.
2. Pour une entrée JSON : `@Valid @RequestBody XxxRequest request`. Valider aussi les listes imbriquées (`@Valid`) et paramètres (`@Positive`, bornes de pagination).
3. Prendre l’email depuis le principal JWT (`Authentication.getName()`, subject configuré comme email), jamais depuis un champ JSON d’acteur. Les services relisent le type du compte en base.
4. Appeler `mapper.toEntity(request)` ou `toModifications(request)`, puis le service avec les identifiants séparés. Exemple conceptuel : `service.creer(mapper.toEntity(request), request.relationId(), authentication.getName())` ; adapter à la signature exacte ci-dessous.
5. Mapper le résultat en Response DTO. Répondre 201 + Location pour une création, 200 pour une lecture/modification/action. Les exceptions métier sont traduites par `ApiExceptionHandler` ; ne pas les avaler dans chaque contrôleur.
6. Ajouter les tests HTTP : entrée invalide → 400, anonyme privé → 401, acteur interdit → 403, absent → 404, conflit → 409, résultat sans entités/secret. Tester aussi le contenu réellement persisté.

## Vérification

Prérequis : Git, JDK 25, `JAVA_HOME` défini, réseau disponible pour la première résolution Maven. Le wrapper fournit Maven.

```powershell
git switch develop
git pull --ff-only origin develop
# Après fusion de cette PR uniquement ; avant, inspecter la branche profacile-correction.
.\mvnw.cmd clean install
.\mvnw.cmd -pl domain test
.\mvnw.cmd -pl rest -am test '-Dtest=*Mapper*Test,ContratsDtoTest,ArchitectureRestTest' '-Dsurefire.failIfNoSpecifiedTests=false'
.\mvnw.cmd -pl bootstrap -am test '-Dtest=ServicesParcoursTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

Sous Linux/macOS, remplacer `.\mvnw.cmd` par `sh mvnw`. Les options `-D` avec points sont citées pour PowerShell. Les tests de services portent encore certains noms `*ExerciceTest` pour garder la continuité avec les contrats étudiants ; **ils s’exécutent désormais tous par défaut**. Aucun profil n’est nécessaire pour les activer ; `-Pexercices-services` reste compatible.

Les tests utilisent H2 et des données fictives ; cela ne remplace pas une recette sur la base de déploiement. Les tests d’architecture empêchent les accès à la DB depuis les mappers/contrôleurs, les dépendances REST du domaine et les services sans interface. Les nouveaux parcours testent la persistance, les droits et les refus, pas seulement la compilation.

## Lancer l’application hors des tests

Configurer `JWT_ISSUER_URI` vers un émetteur JWT réel accessible (signature, issuer et expiration vérifiés). Le subject du jeton correspond à l’email du compte existant en base. Aucun endpoint de login ni fausse clé de production n’est inventé ici. Les tests ont leur propre configuration, sans connexion à un émetteur réel.

La base H2 par défaut est une démonstration **éphémère** (`create-drop`). Aucun compte de production ou médical réel ne doit y être saisi. Pour une utilisation durable, configurer la base et des migrations avant le déploiement. Le serveur HTTP démarre ; les routes métier ne seront disponibles qu’après ajout de leurs contrôleurs.

## Signatures métier à appeler

### AdministrateurService

```java
AideDomicile validerAide(Long aideId, String emailAuthentifie);
java.util.List<be.profacile.menagefacile.domain.model.AlertePlanning> rechercherAlertes(
            String emailAuthentifie);
```

### AdresseService

```java
List<Adresse> rechercherMesAdresses(String emailAuthentifie);
Adresse creer(Adresse donnees, String emailAuthentifie);
Adresse modifier(Long id, Adresse donnees, Integer surfaceM2, Integer nbPieces, Boolean animaux, String emailAuthentifie);
```

### AideDomicileService

```java
List<AideDomicile> rechercher(Long serviceId, String codePostal);
List<Prestation> consulterMonPlanning(LocalDate debut, LocalDate fin, String emailAuthentifie);
```

### ClientService

```java
Client consulterMonProfil(String emailAuthentifie);
```

### DisponibiliteService

```java
List<Disponibilite> remplacerMesPlages(List<Disponibilite> plages, String emailAuthentifie);
```

### IndisponibiliteService

```java
Indisponibilite declarer(Indisponibilite donnees, String emailAuthentifie);
```

### PrestationService

```java
String consulterConsignesAcces(Long id, String emailAuthentifie);
List<Prestation> rechercherMesPrestations(String emailAuthentifie);
Prestation annuler(Long id, String emailAuthentifie);
Prestation evaluer(Long id, Integer note, String commentaire, String emailAuthentifie);
Prestation affecter(Long id, Long aideId, String emailAuthentifie);
Prestation accepter(Long id, String emailAuthentifie);
Prestation refuser(Long id, String emailAuthentifie);
Prestation pointerDebut(Long id, String emailAuthentifie);
Prestation pointerFin(Long id, String emailAuthentifie);
```

### ReservationService

```java
Reservation creer(Reservation donnees, Long serviceId, Long adresseId, String emailAuthentifie);
List<Reservation> rechercherMesReservations(String emailAuthentifie);
```

### ServiceService

```java
Service creer(Service donnees, String emailAuthentifie);
```

### UtilisateurService

```java
Utilisateur consulterCompteConnecte(String emailAuthentifie);
```

### ZoneInterventionService

```java
List<ZoneIntervention> rechercherMesZones(String emailAuthentifie);
ZoneIntervention ajouterMaZone(String codePostal, String emailAuthentifie);
```
