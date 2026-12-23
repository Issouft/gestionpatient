# Architecture du projet gestionpatient

> **Statut : validé par le groupe et fusionné dans `main`.**

## 1. Pourquoi on change

Aujourd'hui, toutes les entités sont dans le dossier `entities` et tous les DTO dans le dossier `dto`. Cela pose deux problèmes :

- **On ne voit pas qui s'occupe de quoi.** Les classes de tous les sujets sont mélangées, et il est difficile de se répartir le travail.
- **La plupart des DTO contiennent des entités.** 11 DTO sur 17 sont concernés, alors qu'un DTO sert justement à ne pas exposer les entités.

Nous allons donc ranger le code **par domaine** et corriger le contenu des DTO.

Ce document explique seulement l'organisation du code. Pour installer et lancer le projet, lisez le [README](README.md).

Ce changement ne modifie ni les fonctionnalités ni les tables de la base de données. Le déplacement des fichiers change seulement leur emplacement et leurs `import`.

## 2. La nouvelle organisation

```text
com.forceN.gestionpatient
├── commun
│   ├── AbstractEntity
│   ├── config    : SwaggerConfig (page de test /swagger-ui.html ; groupes de routes par partie)
│   └── exception : CodeErreur, ApplicationException, GlobalExceptionHandler
│
├── etablissement                   ← socle SaaS : les établissements de la plateforme
│   ├── entities   : Etablissement, Affiliation (tel compte a tel rôle dans tel établissement)
│   ├── enums      : TypeEtablissement (CLINIQUE, CABINET, PHARMACIE, LABORATOIRE), StatutAffiliation
│   ├── dto        : EtablissementDto, AccesEtablissementDto, EtablissementPublicDto (fiche de l'annuaire)
│   ├── exception  : EtablissementErreur
│   ├── controller : EtablissementController (super-administrateur),
│   │                AnnuaireEtablissementController (GET /annuaire/etablissements, public)
│   ├── service    : EtablissementService, AffiliationService (où une personne travaille, quelles cliniques
│   │                un patient a rejointes : utilisé par la sécurité et par les autres parties)
│   └── repository : EtablissementRepository, AffiliationRepository
│
├── securite                        ← Partie 1
│   ├── config     : SecurityConfig
│   ├── permission : Permission, RolePermissions (les droits de chaque rôle)
│   ├── jwt        : JwtService, JwtFiltre, JetonLu
│   ├── controller : AuthController
│   ├── service    : AuthService, UtilisateurConnecteService, CompteAuthentifie (la personne connectée)
│   ├── dto        : ConnexionRequete, ConnexionReponse, ChoixEtablissementRequete,
│   │                ChoixMotDePasseRequete, MotDePasseOublieRequete
│   └── exception  : SecuriteErreur, SecuriteErreurHandler
│
├── utilisateur                     ← Partie 1
│   ├── entities : Utilisateur, Patient, Medecin, Secretaire, Pharmacien, Administrateur, SuperAdministrateur
│   ├── dto      : UtilisateurDto, PatientDto, MedecinDto, MedecinPublicDto (réponses) ;
│   │              PatientInscriptionDto, PersonnelCreationDto, AdministrateurInvitationDto,
│   │              ModificationProfilDto, ChangementMotDePasseDto (requêtes)
│   ├── enums    : Role, Sexe
│   ├── exception : UtilisateurErreur
│   ├── controller : UtilisateurController, PersonnelController, AnnuaireMedecinController (public),
│   │                PatientEtablissementController (les cliniques du patient),
│   │                AdministrateurEtablissementController (POST /etablissements/{id}/administrateurs :
│   │                ici et pas dans etablissement, car c'est ce module qui crée les comptes)
│   ├── service
│   └── repository
│
├── rendezvous                      ← Partie 2  Prudence KANVI
│   ├── entities : Planning, Creneau, RendezVous, Notification
│   ├── dto      : PlanningDto, CreneauDto, RendezVousDto, NotificationDto
│   ├── enums    : StatutRendezVous, TypeNotification
│   ├── exception : RendezVousErreur
│   ├── controller
│   ├── service
│   └── repository
│
└── medical                         ← Partie 3
    ├── entities : DossierPatient, Consultation, Ordonnance, LigneOrdonnance,
    │              Medicament, DemandeDisponibilite, Rapport
    ├── dto      : DossierPatientDto, ConsultationDto, OrdonnanceDto, LigneOrdonnanceDto,
    │              MedicamentDto, DemandeDisponibiliteDto, RapportDto
    ├── enums    : StatutDemande, TypeRapport
    ├── exception : MedicalErreur
    ├── controller
    ├── service
    └── repository
```

Le fichier `dto/Consultation.java` sera renommé `ConsultationDto.java`, pour suivre le même nom que les autres DTO.

Les dossiers `controller`, `service` et `repository` sont prêts mais encore vides. Le fichier `.gitkeep` qu'ils contiennent sert seulement à les conserver dans Git, car Git n'enregistre pas les dossiers vides. La façon de les remplir sera ajoutée à ce document plus tard.

Le frontend Angular est dans le dossier `frontend/`, organisé de la même façon : `core/` pour ce qui sert partout (session, jeton, erreurs, modèles) et `features/` avec un dossier par domaine. Voir [frontend/README.md](frontend/README.md).

## 3. Les notions à connaître

### Une entité

Une **entité** représente une table de la base de données. `Patient`, par exemple, correspond à la table `patient`, et hérite de `Utilisateur`, qui contient notamment le hash du mot de passe.

### Un DTO

Un **DTO** (*Data Transfer Object*) contient uniquement les données échangées avec l'extérieur de l'application. On choisit ainsi ce qu'on montre, au lieu d'envoyer toute la table.

Par exemple, un `PatientDto` peut contenir le nom et la date de naissance du patient, mais jamais son mot de passe.

### Pourquoi un DTO ne doit pas contenir d'entité

Voici ce que contenait `RendezVousDto` au départ :

```java
private Patient patient;     // le patient complet, avec son email et son mot de passe haché
private Medecin medecin;     // le médecin complet
```

Pour afficher un rendez-vous, on transportait donc tout le patient et tout le médecin, alors qu'il suffit de savoir de qui il s'agit. Voici ce qu'il contient maintenant :

```java
private Integer patientId;   // uniquement l'identifiant du patient
private Integer medecinId;   // uniquement l'identifiant du médecin
```

## 4. Qui fait quoi

| Partie | Domaine | Responsable |
|---|---|---|
| 1 | `utilisateur` et `securite` : les comptes, les profils et la connexion | MLG |
| 2 | `rendezvous` : les plannings, les créneaux, les rendez-vous et les notifications | *à décider* |
| 3 | `medical` : les dossiers, les consultations, les ordonnances, les médicaments et les rapports | *à décider* |

Le responsable d'une partie s'en occupe en priorité et connaît bien ses classes. Cela n'interdit pas aux autres de la lire ou de poser des questions.

## 5. Les règles communes

1. **Chacun travaille dans le dossier de son domaine.** Cela limite les conflits Git.
2. **Une nouvelle classe va dans le domaine qu'elle concerne.** En cas de doute, demandez au groupe avant de la créer.
3. **`commun` contient seulement ce qui sert à tous les domaines.** Ce n'est pas un dossier pour les classes qu'on ne sait pas où ranger.
4. **Un DTO ne contient jamais d'entité.** Il utilise un identifiant, comme `patientId`, ou un autre DTO.
5. **Un DTO n'a pas d'annotation JPA** (`@Entity`, `@Column`, `@PrePersist`, etc.).
6. **Un domaine peut utiliser les classes d'un autre.** `RendezVous` utilise `Patient`, par exemple, et c'est normal.
7. **Avant de modifier une classe d'un autre domaine ou un fichier partagé, prévenez son responsable.** Les fichiers partagés sont notamment `commun`, `pom.xml` et `application.properties`.
8. **Toute modification d'une table passe par une migration Flyway.** Une nouvelle entité ou un nouveau champ s'accompagne d'un fichier `V<numéro>__<description>.sql` dans `src/main/resources/db/migration`. Un fichier de migration déjà fusionné dans `main` ne se modifie jamais : on en ajoute un nouveau. Voir le README, « Modifier la base de données ».

## 6. Comment gérer une erreur

On ne sait pas encore quelles erreurs le projet aura. On les ajoute donc au fur et à mesure, dans le domaine concerné. **Le dossier `exception` d'un domaine montre toutes ses erreurs.**

Le service lance l'exception, et `GlobalExceptionHandler` la transforme toute seule en réponse JSON. On n'écrit donc pas de `try/catch` dans les contrôleurs pour renvoyer une erreur.

### Ajouter une erreur

**1. Ajoutez une ligne dans l'enum de votre domaine, avant le point-virgule :**

```java
public enum RendezVousErreur implements CodeErreur {
    CRENEAU_DEJA_RESERVE(HttpStatus.CONFLICT, "Créneau déjà réservé")
    ;
    // ...
}
```

Si l'enum contient plusieurs erreurs, séparez-les par des virgules.

**2. Lancez-la depuis votre service :**

```java
throw new ApplicationException(RendezVousErreur.CRENEAU_DEJA_RESERVE, "Le créneau 5 est déjà réservé");
```

**Le client reçoit alors cette réponse, avec le code HTTP 409 :**

```json
{
  "status": 409,
  "title": "Créneau déjà réservé",
  "detail": "Le créneau 5 est déjà réservé",
  "code": "CRENEAU_DEJA_RESERVE",
  "instance": "/chemin/de/la/requete"
}
```

### Créer une classe d'exception

Une ligne dans l'enum suffit dans la plupart des cas. Créez une classe seulement si l'erreur a besoin de données ou d'un traitement particuliers. Placez-la dans le dossier `exception` de votre domaine et faites-la hériter de `ApplicationException` :

```java
public class StockInsuffisantException extends ApplicationException {

    public StockInsuffisantException(String medicament) {
        super(MedicalErreur.STOCK_INSUFFISANT, "Stock insuffisant pour " + medicament);
    }
}
```

### Les règles

- **Ne modifiez pas `GlobalExceptionHandler` pour ajouter une erreur.** Il prend déjà en charge tout ce qui hérite de `ApplicationException`.
- **Ne changez pas le nom d'une erreur déjà utilisée.** Le client peut s'appuyer sur la valeur de `code`. Le texte de `detail`, lui, peut changer.
- **Ne mettez pas de donnée médicale, de mot de passe ou de détail technique dans le message.** Le client le reçoit tel quel.
- **Les erreurs imprévues sont déjà gérées.** Le client reçoit un message générique avec le code HTTP 500, et le détail reste dans les logs.

## 7. La sécurité

### Comment ça marche

```text
1. Connexion : POST /auth/connexion avec l'email et le mot de passe → le serveur renvoie un jeton JWT
2. Requêtes  : le client envoie l'en-tête  Authorization: Bearer <jeton>
3. Contrôle  : le filtre JWT identifie l'utilisateur, puis ses droits sont vérifiés
```

Un **jeton JWT** est comme un badge signé par le serveur. Il est valable 60 minutes. Ensuite, il faut se reconnecter.

### L'établissement dans le jeton (SaaS)

Le personnel travaille **dans un établissement à la fois**. Son jeton contient l'email et l'`id` de cet établissement, **mais jamais son rôle ni ses permissions**.

À chaque requête, `JwtFiltre` relit en base le compte et les affiliations (via `AffiliationService`), puis calcule les permissions avec `RolePermissions` à partir du rôle de la personne **dans cet établissement**. Ainsi, une affiliation suspendue, un établissement désactivé, un compte désactivé ou un mot de passe changé coupent l'accès dès la requête suivante, sans attendre la fin du jeton.

| Qui | Son jeton | Ses permissions |
|---|---|---|
| Patient | Sans établissement : il agit pour lui-même, dans toutes ses cliniques | Celles du rôle `PATIENT` |
| Super-administrateur | Sans établissement : il gère la plateforme | Seulement `ETABLISSEMENT_GERER`. **Aucune donnée des cliniques**, par décision du groupe |
| Personnel avec un seul établissement | Avec cet établissement, dès la connexion | Celles de ses rôles dans cet établissement |
| Personnel avec plusieurs établissements | Sans établissement à la connexion, puis avec celui choisi par `POST /auth/etablissement` | Aucune tant qu'il n'a pas choisi : `403 ETABLISSEMENT_NON_CHOISI` |

Dans un contrôleur, `@AuthenticationPrincipal CompteAuthentifie connecte` donne l'email (`connecte.email()`) et l'établissement de la session (`connecte.etablissementId()`). Les contrôleurs qui reçoivent `UserDetails` continuent de marcher.

**Toutes les routes sont fermées par défaut.** Seules ces routes sont publiques :

| Route | Pourquoi elle est publique |
|---|---|
| `POST /auth/inscription` | Le patient n'a pas encore de compte |
| `POST /auth/connexion` | C'est elle qui donne le jeton |
| `POST /auth/activation` | Le personnel n'a pas encore de mot de passe. C'est le jeton reçu par email, valable 48 heures et une seule fois, qui prouve son identité |
| `POST /auth/mot-de-passe-oublie` et `POST /auth/reinitialisation` | La personne a perdu son mot de passe. C'est le jeton reçu par email, valable 1 heure et une seule fois, qui prouve son identité |
| `GET /annuaire/**` | Le patient choisit sa clinique et son médecin avant d'avoir un compte. Lecture seule, fiches publiques seulement (`EtablissementPublicDto`, `MedecinPublicDto`) |
| `GET /swagger-ui.html`, `/swagger-ui/**` et `/v3/api-docs/**` | La page de test et la liste des routes. Les routes elles-mêmes restent protégées. Désactivées en production avec `SWAGGER_ACTIF=false` |

Pour rendre une autre route publique, il faut l'ajouter dans `SecurityConfig`. Expliquez pourquoi dans la description de la PR, pour que le groupe puisse la valider avant la fusion.

### Les trois niveaux de protection

| Niveau | Question | Où | Réponse si refus |
|---|---|---|---|
| 1. Identité | Qui es-tu ? | `JwtFiltre`, déjà en place | 401 |
| 2. Permission | As-tu le droit de faire cette action ? | Contrôleur, avec `@PreAuthorize` | 403 |
| 3. Propriété | Cette donnée te concerne-t-elle ? | Service, à écrire pour chaque donnée sensible | 403 |

**Une route vérifie une permission, jamais un rôle :**

```java
@PreAuthorize("hasAuthority('CONSULTATION_CREER')")
```

- Les permissions sont listées dans `securite/permission/Permission.java`.
- Les permissions de chaque rôle sont décidées à un seul endroit : `securite/permission/RolePermissions.java`.
- Pour une nouvelle route, réutilisez une permission qui a le même sens. Sinon, ajoutez-en une dans `Permission`, puis donnez-la aux rôles concernés dans `RolePermissions`.

Ainsi, changer les droits d'un rôle, ou ajouter un rôle comme infirmier ou laborantin, ne demande aucune modification des contrôleurs. N'utilisez plus `hasRole('MEDECIN')` : la route serait liée à un rôle et échapperait à `RolePermissions`.

**Le niveau 3 est obligatoire pour les données médicales.** La permission seule ne suffit pas : un patient connecté pourrait lire le dossier d'un autre en changeant l'`id` dans l'URL. Le service doit donc vérifier que la donnée appartient bien à la personne connectée, ou qu'elle a le droit d'y accéder.

**Un établissement ne voit que ses patients.** Un patient rejoint lui-même une clinique (à l'inscription ou avec `POST /patients/moi/etablissements/{id}`). Avant de montrer ou de créer une donnée d'un patient (rendez-vous, dossier...) pour l'établissement de la session, le service vérifie :

```java
affiliationService.estPatientDe(patientId, connecte.etablissementId())
```

Elle est vraie seulement si le patient a rejoint cet établissement, que son adhésion est active et que l'établissement est actif. Sinon, répondez `404` : l'établissement n'a pas à savoir que ce patient existe.
