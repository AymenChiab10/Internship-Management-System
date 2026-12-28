# Rapport d'Architecture Logicielle — Internship Management System

> **Établissement** : Institut International de Technologie (IIT) — Université Nord Américaine privée
> **Module** : Architectures logicielles évoluées : Framework Spring (S1 / 2026–2027)
> **Sujet** : Gestion des stages et du suivi des étudiants (*Internship Management System*)
> **Format** : Rapport structuré (équivalent 15–20 pages hors annexes à l'export PDF/Word)

---

## Table des matières

1. [Introduction et cahier des charges](#1-introduction-et-cahier-des-charges)
2. [Architecture logicielle](#2-architecture-logicielle)
   - [Patterns de conception](#26-patterns-de-conception)
3. [Conception UML](#3-conception-uml)
4. [Réalisation technique](#4-réalisation-technique)
5. [Collaboration et intégration](#5-collaboration-et-intégration)
6. [Tests et déploiement](#6-tests-et-déploiement)

---

## 1. Introduction et cahier des charges

### 1.1 Contexte et problématique

Au sein d'un établissement universitaire d'ingénierie, la gestion des stages (initiation, perfectionnement et projet de fin d'études) implique une coordination continue entre trois parties prenantes : l'administration pédagogique, les enseignants encadrants et les étudiants stagiaires. Lorsque cette coordination repose sur des échanges dispersés (courriels, tableurs locaux, documents partagés), plusieurs risques apparaissent : perte d'historique, absence de visibilité sur l'état d'avancement des travaux, suivi hétérogène des réunions, et risque de doublon ou d'erreur d'affectation.

Le projet **Internship Management System** répond à ce besoin en centralisant l'ensemble du cycle de vie d'un stage dans une application web universitaire sécurisée, modulaire, testable et conteneurisée.

### 1.2 Objectifs pédagogiques et techniques

Le projet poursuit simultanément cinq objectifs :

1. Concevoir une **architecture logicielle en couches** respectant SOLID, DRY et KISS avec séparation stricte des responsabilités.
2. Mettre en œuvre une **architecture web hybride** associant **SSR** (Spring MVC + Thymeleaf) et **CSR** (API REST JSON + JavaScript `fetch`).
3. Garantir une **sécurité complète** combinant authentification, autorisation par rôle (RBAC) et contrôle d'accès par donnée/affectation (ABAC).
4. Industrialiser la **qualité et le déploiement** via des tests automatisés (JUnit 5, Mockito, `@DataJpaTest`, `MockMvc`), Flyway et Docker Compose.
5. Structurer le **travail collaboratif à trois** sur Git/GitHub avec des contrats d'interface explicites, branches et Pull Requests.

### 1.3 Acteurs et besoins fonctionnels

| Acteur | Rôle technique | Responsabilités fonctionnelles principales |
| :--- | :--- | :--- |
| **Administrateur pédagogique** | `ROLE_ADMIN` | CRUD complet des étudiants, enseignants et entreprises ; création/modification/suppression contrôlée des stages ; affectation et réaffectation d'un enseignant encadrant ; consultation globale filtrée et paginée ; pilotage par statistiques globales. |
| **Enseignant encadrant** | `ROLE_TEACHER` | Consultation exclusive de ses étudiants affectés ; consultation détaillée des stages encadrés ; planification, modification (statut, compte rendu) et suppression des réunions ; ajout d'observations, recommandations et alertes ; consultation des avancements/livrables ; validation ou demande de révision des étapes de progression. |
| **Étudiant stagiaire** | `ROLE_STUDENT` | Consultation exclusive de ses propres stages et de son encadrant ; déclaration périodique d'avancement (0–100 %) ; dépôt d'informations et de liens sécurisés (`http/https`) vers ses livrables ; consultation des observations de son encadrant ; consultation et soumission de ses étapes pour validation. |

### 1.4 Exigences non fonctionnelles (ENF)

| Code | Exigence | Mise en œuvre retenue |
| :--- | :--- | :--- |
| **ENF-01** | Maintenabilité & évolutivité | Séparation stricte `controller`, `service`, `repository`, `entity`, `dto`, `mapper`, `security`, `config`, `exception`. |
| **ENF-02** | Sécurité | Hachage `BCrypt`, session HTTP (`JSESSIONID`), CSRF actif sur SSR et CSR, RBAC + `InternshipAccessGuard`, échappement HTML anti-XSS dans le client JS. |
| **ENF-03** | Intégrité des données | Triple barrière : contraintes SQL Flyway (`PK`, `FK`, `UNIQUE`, `CHECK`, `ON DELETE`), Jakarta Bean Validation et validations métier `Service`. |
| **ENF-04** | Ergonomie | Interface Bootstrap 5.3.3 responsive, messages flash SSR, toasts CSR, formulaires avec retours d'erreur par champ. |
| **ENF-05** | Portabilité | `Dockerfile` multi-stage (Java 21 non-root) + `docker-compose.yml` avec volume persistant MySQL 8 et healthcheck. |
| **ENF-06** | Testabilité | 31 tests automatisés exécutables sans MySQL externe grâce au profil `test` (H2 en mode MySQL). |
| **ENF-07** | Performance | `spring.jpa.open-in-view=false`, requêtes ciblées `@EntityGraph` contre le problème N+1, pagination côté base, index SQL composites. |

### 1.5 Catalogue des règles métier (`RM-01` à `RM-20`)

| Code | Règle métier | Couche de contrôle |
| :--- | :--- | :--- |
| **RM-01** | Email unique (login) et mot de passe haché en `BCrypt`. | SQL `UNIQUE` + `Service` + `SecurityConfig` |
| **RM-02** | Création atomique (`@Transactional`) du compte `User` lors de la création d'un `Student` ou d'un `Teacher`. | `StudentServiceImpl` / `TeacherServiceImpl` |
| **RM-03** | Un compte désactivé (`enabled=false`) ne peut plus se connecter tout en préservant l'historique. | `CustomUserDetails` |
| **RM-04** | Champs obligatoires d'un stage : étudiant, entreprise, titre, année (`YYYY-YYYY`), type, dates. | Bean Validation + SQL `NOT NULL` |
| **RM-05** | Date de fin strictement postérieure à la date de début (`endDate > startDate`). | `InternshipServiceImpl` + SQL `CHECK` |
| **RM-06** | Au plus un stage actif (`PLANNED` ou `IN_PROGRESS`) par étudiant, année universitaire et type. | `InternshipServiceImpl` |
| **RM-07** | L'enseignant est nullable à la création et affectable/réaffectable uniquement par `ROLE_ADMIN`. | `InternshipServiceImpl` + `@PreAuthorize` |
| **RM-08** | Génération automatique de 5 étapes standard à la création d'un stage. | `DefaultInternshipStepFactory` + `InternshipServiceImpl` |
| **RM-09** | Clôture (`COMPLETED`) refusée tant que toutes les étapes ne sont pas `VALIDATED`. | `CompletedInternshipStrategy` |
| **RM-10** | Suppression physique interdite pour un étudiant, enseignant ou entreprise référencé par un stage (`409`). | Services + SQL `ON DELETE RESTRICT` |
| **RM-11** | Suppression physique d'un stage autorisée uniquement aux statuts `PLANNED` ou `CANCELLED`. | `InternshipServiceImpl.delete` |
| **RM-12** | Unicité de `orderIndex` des étapes au sein d'un même stage. | `InternshipStepServiceImpl` + SQL `UNIQUE` |
| **RM-13** | Workflow étape : soumission par l'étudiant (hors `VALIDATED`), validation (`VALIDATED` / `NEEDS_REVISION`) par l'enseignant affecté avec horodatage serveur. | `InternshipStepServiceImpl` |
| **RM-14** | Pourcentage d'avancement borné entre `0` et `100` inclus. | Bean Validation + SQL `CHECK` |
| **RM-15** | URL de livrable limitée à `http://` ou `https://`. | `@Pattern` + contrôle `isSafeHttpUrl` JS |
| **RM-16** | Cohérence croisée : une étape ou réunion liée à un avancement, livrable ou observation doit appartenir au même stage. | `Progress/Deliverable/ObservationServiceImpl` |
| **RM-17** | Seul l'enseignant affecté crée/modifie/supprime une réunion (date future à la création, durée 15–240 min). | `MeetingServiceImpl` + SQL `CHECK` |
| **RM-18** | L'étudiant consulte les observations mais ne peut ni les créer, modifier ni supprimer. | `@PreAuthorize` + `InternshipAccessGuard` |
| **RM-19** | Un étudiant n'accède qu'aux données de son propre stage (`403` sinon). | `InternshipAccessGuard.assertOwnerStudent` |
| **RM-20** | Un enseignant ne gère que les stages qui lui sont affectés (`403` sinon). | `InternshipAccessGuard.assertAssignedTeacher` |

---

## 2. Architecture logicielle

### 2.1 Style architectural retenu

L'application adopte une **architecture monolithique modulaire en couches (N-Tier)** combinée à un **modèle de présentation hybride SSR / CSR**. Ce choix est parfaitement adapté à la taille d'une équipe universitaire de trois développeurs et aux exigences d'un système académique :

- **Déploiement simple et cohérent** : une seule unité exécutable (`app.jar`) connectée à MySQL 8.
- **Partage integral de la logique métier** : les contrôleurs MVC (`controller.web`) et REST (`controller.api`) délèguent systématiquement à la même couche `service`, évitant toute divergence fonctionnelle.
- **Modularité interne forte** : découpage strict en paquetages métier et techniques permettant la séparation claire des tâches à trois.

### 2.2 Découpage logique et responsabilités des couches

| Couche | Paquetage Java | Responsabilité unique | Ce qu'elle ne doit pas faire |
| :--- | :--- | :--- | :--- |
| **Présentation SSR** | `controller.web`, `controller.web.form` | Gérer les routes HTML, lier les formulaires Thymeleaf, afficher les erreurs et rediriger avec messages flash. | Contenir de logique métier ou accéder aux repositories. |
| **Présentation REST** | `controller.api` | Exposer les endpoints JSON, valider les corps `@Valid`, renvoyer les codes HTTP appropriés. | Manipuler directement des entités JPA ou du SQL. |
| **Échange & Mapping** | `dto.request`, `dto.response`, `mapper` | Transporter des données immuables (`record`) et convertir explicitement Entity ↔ DTO. | Porter des annotations JPA ou de la logique de sécurité. |
| **Métier** | `service`, `service.impl` | Implémenter les règles `RM-01` à `RM-20`, orchestrer les transactions (`@Transactional`) et appeler `InternshipAccessGuard`. | Retourner des objets HTTP ou des noms de templates. |
| **Sécurité** | `security`, `config` | Authentifier (`UserDetailsService`), protéger les routes HTTP/CSRF et vérifier l'ownership des données. | Dupliquer les règles dans les vues uniquement. |
| **Erreurs** | `exception` | Typer les erreurs métier et les traduire en HTML (`@ControllerAdvice`) ou JSON (`@RestControllerAdvice`). | Exposer des traces de pile (`stacktrace`) au client. |
| **Persistance** | `repository`, `entity`, `entity.enums` | Mapper le schéma relationnel MySQL 8 et exécuter les requêtes Spring Data JPA optimisées (`@EntityGraph`). | Valider des règles d'affichage ou de contrôle d'accès. |

### 2.3 Découpage physique (arborescence du projet)

```text
architecture logicielle/
├── pom.xml                                  # Descripteur Maven (Spring Boot 3.5.16, Java 21)
├── Dockerfile                               # Build multi-stage + image runtime JRE 21 Alpine
├── .dockerignore
├── docker-compose.yml                       # Orchestration app + mysql:8.0 + volume persistant
├── .env.example                             # Modèle de variables d'environnement
├── README.md
├── docs/
│   └── RAPPORT_ARCHITECTURE.md
└── src/
    ├── main/
    │   ├── java/com/iit/internship/
    │   │   ├── InternshipManagementApplication.java
    │   │   ├── config/                      # SecurityConfig, DataInitializer
    │   │   ├── security/                    # CustomUserDetails*, InternshipAccessGuard
    │   │   ├── entity/ (+ enums/)           # 10 entités JPA + 8 énumérations
    │   │   ├── repository/                  # 10 interfaces Spring Data JPA
    │   │   ├── dto/ (request/, response/)   # 23 Java records + Bean Validation
    │   │   ├── mapper/                      # 5 mappers @Component manuels
    │   │   ├── exception/                   # Exceptions + handlers Web et REST
    │   │   ├── service/ (+ impl/)           # 10 interfaces + implémentations métier
    │   │   └── controller/
    │   │       ├── web/ (+ form/)           # 9 contrôleurs MVC + 4 form backing objects
    │   │       └── api/                     # 7 contrôleurs REST documentés OpenAPI
    │   └── resources/
    │       ├── application*.yml             # Profils commun, dev, docker
    │       ├── db/migration/V1__init_schema.sql
    │       ├── templates/                   # Layout, fragments, auth, error, admin, teacher, student
    │       └── static/ (css/, js/)          # app.css + api.js, admin-dashboard.js, internship-tracking.js
    └── test/
        ├── resources/application-test.yml   # Profil H2 en mode MySQL
        └── java/com/iit/internship/         # Tests unitaires, JPA, REST/Sécurité et SSR
```

### 2.4 Comparaison et justification de l'approche hybride SSR / CSR

| Critère | SSR (Spring MVC + Thymeleaf) | CSR (REST API + JavaScript `fetch`) |
| :--- | :--- | :--- |
| **Lieu de rendu HTML** | Serveur (moteur Thymeleaf) | Navigateur (manipulation DOM sécurisée) |
| **Format réseau principal** | `text/html` (page complète) | `application/json` (DTO légers) |
| **Expérience utilisateur** | Navigation classique avec rechargement | Mises à jour instantanées sans rechargement global |
| **Usages retenus dans le projet** | Connexion, layout/navigation par rôle, tableaux CRUD Admin, formulaires avec validation serveur | Statistiques dynamiques du dashboard Admin, suivi temps réel d'un stage (étapes, avancements, livrables, réunions, observations) |
| **Gestion des erreurs** | Pages HTML dédiées (`403`/`404`/`500`) + `BindingResult` / flash attributes | `ApiErrorResponse` JSON (`400`/`401`/`403`/`404`/`409`/`500`) + `fieldErrors` affichés inline ou via toast |

**Pourquoi cette intégration hybride ?**
Les écrans d'administration et d'authentification bénéficient de la simplicité, du typage fort et de la robustesse de Thymeleaf/Spring MVC. À l'inverse, le suivi d'un stage (coeur interactif du métier) regroupe cinq onglets corrélés : passer en CSR évite de recharger toute la page à chaque soumission d'avancement, validation d'étape ou ajout de réunion, tout en réutilisant la même session authentifiée (`JSESSIONID`) et le même jeton CSRF.

### 2.5 Justification des décisions techniques majeures

- **Java 21 & Spring Boot `3.5.16`** : dernière version LTS Java (records natifs, switch expressions) et branche finale stable OSS de Spring Boot 3.5.x compatible `springdoc-openapi 2.10.3`.
- **Flyway (`V1__init_schema.sql`) + `ddl-auto: validate`** : garantit un schéma MySQL 8 déterministe, versionné et reproductible en Docker, là où `ddl-auto=update` risque des dérives silencieuses.
- **Associations JPA unidirectionnelles `@OneToOne` / `@ManyToOne(LAZY)`** : supprime les cycles d'objets, les erreurs `MultipleBagFetchException` et la tentation d'exposer les entités en JSON.
- **Java 21 `record` pour les DTO + Mappers manuels `@Component`** : immuabilité, lisibilité totale pour le jury et l'équipe sans dépendance de génération de code (Lombok/MapStruct).
- **`open-in-view: false`** : empêche les requêtes SQL accidentelles dans les templates Thymeleaf et force un chargement explicite (`@EntityGraph`) dans la couche persistance.

### 2.6 Patterns de conception

| Pattern | Emplacement | Rôle dans le projet |
| :--- | :--- | :--- |
| **Factory** | `service.factory.InternshipStepFactory` | Centralise la création des cinq étapes standard d'un stage. `InternshipServiceImpl` délègue leur construction à `DefaultInternshipStepFactory`. |
| **Specification** | `repository.specification.InternshipSpecifications` | Construit des critères JPA composables pour filtrer les stages par statut, type, année et mot-clé, en complément de la pagination existante. |
| **Strategy** | `service.strategy.InternshipStatusStrategy` et ses implémentations | Encapsule les règles par statut du stage (création, modification, suppression et clôture), sélectionnées par `InternshipStatusStrategyRegistry`. |
| **Observer** | `event.*` et `InternshipNotificationObserver` | Publie des événements après création/affectation d'un stage ou planification d'une réunion. L'observateur les traite après validation de la transaction. |
| **Adapter** | `service.storage.DeliverableStorageAdapter` | Isole le service des livrables du mode de stockage des URL externes. L'adaptateur actuel accepte les URL HTTP/HTTPS et ne supprime pas la ressource distante. |

Ces patterns gardent leurs responsabilités dans les couches service et persistance. L'Observer fournit actuellement un point d'extension journalisé après commit ; il ne déclenche pas encore d'envoi de courriel ou de notification utilisateur.

---

## 3. Conception UML

### 3.1 Diagramme de paquetages

```mermaid
flowchart TD
    subgraph PRES["Couche Presentation"]
        WEB["controller.web + form (SSR)"]
        API["controller.api (REST CSR)"]
        TPL["templates (Thymeleaf)"]
        JS["static/js (Fetch CSR)"]
    end

    subgraph EXCH["Couche Echange & Mapping"]
        DTO["dto.request / dto.response"]
        MAPPER["mapper"]
    end

    subgraph BIZ["Couche Metier & Securite"]
        SVC["service / service.impl"]
        SEC["security (UserDetails, AccessGuard)"]
        EXC["exception (Web & REST Handlers)"]
    end

    subgraph DATA["Couche Persistance"]
        REPO["repository (Spring Data JPA)"]
        ENT["entity / entity.enums"]
    end

    subgraph CFG["Configuration"]
        CONFIG["config (SecurityConfig, DataInitializer)"]
    end

    TPL -.-> WEB
    JS -.-> API
    WEB --> SVC
    WEB --> DTO
    API --> SVC
    API --> DTO
    SVC --> REPO
    SVC --> MAPPER
    SVC --> SEC
    SVC --> EXC
    MAPPER --> DTO
    MAPPER --> ENT
    REPO --> ENT
    SEC --> REPO
    CONFIG --> SEC
    CONFIG --> REPO
    EXC -.-> WEB
    EXC -.-> API
```

> **Commentaire UML** : Ce diagramme de paquetages illustre une architecture strictement **acyclique** où les flèches de dépendance pointent du haut (Présentation) vers le bas (Persistance). Les contrôleurs SSR et REST dépendent des mêmes interfaces de service, sans jamais accéder directement aux repositories ni aux entités JPA. Le paquetage `config` assemble la sécurité et l'initialisation des données sans être appelé par les couches métier.

### 3.2 Diagrammes de classes par couche

#### 3.2.1 Couche Domaine / Persistance (`entity` & `entity.enums`)

```mermaid
classDiagram
    direction TB

    class User {
        -Long id
        -String email
        -String passwordHash
        -Role role
        -boolean enabled
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
    }
    class Student {
        -Long id
        -String studentCode
        -String firstName
        -String lastName
        -String phone
        -String program
        -String academicLevel
    }
    class Teacher {
        -Long id
        -String teacherCode
        -String firstName
        -String lastName
        -String phone
        -String department
        -String specialty
    }
    class Company {
        -Long id
        -String name
        -String sector
        -String address
        -String city
        -String country
        -String website
        -String contactName
        -String contactEmail
        -String contactPhone
    }
    class Internship {
        -Long id
        -String title
        -String description
        -String academicYear
        -InternshipType internshipType
        -LocalDate startDate
        -LocalDate endDate
        -InternshipStatus status
        -String companySupervisorName
        -String companySupervisorEmail
    }
    class InternshipStep {
        -Long id
        -String title
        -String description
        -Integer orderIndex
        -LocalDate dueDate
        -StepStatus status
        -LocalDateTime validatedAt
        -String validationComment
    }
    class Meeting {
        -Long id
        -String title
        -LocalDateTime scheduledAt
        -Integer durationMinutes
        -MeetingMode mode
        -String locationOrLink
        -String agenda
        -String summary
        -MeetingStatus status
    }
    class Progress {
        -Long id
        -String title
        -String description
        -Integer completionPercentage
        -LocalDateTime declaredAt
    }
    class Deliverable {
        -Long id
        -String title
        -String description
        -DeliverableType type
        -String resourceUrl
        -LocalDateTime submittedAt
    }
    class Observation {
        -Long id
        -ObservationType type
        -String content
        -LocalDateTime createdAt
    }

    Student "1" --> "1" User : user
    Teacher "1" --> "1" User : user
    Internship "*" --> "1" Student : student
    Internship "*" --> "0..1" Teacher : teacher
    Internship "*" --> "1" Company : company
    InternshipStep "*" --> "1" Internship : internship
    InternshipStep "*" --> "0..1" Teacher : validatedBy
    Meeting "*" --> "1" Internship : internship
    Meeting "*" --> "1" Teacher : teacher
    Progress "*" --> "1" Internship : internship
    Progress "*" --> "0..1" InternshipStep : step
    Deliverable "*" --> "1" Internship : internship
    Deliverable "*" --> "0..1" InternshipStep : step
    Observation "*" --> "1" Internship : internship
    Observation "*" --> "1" Teacher : authorTeacher
    Observation "*" --> "0..1" InternshipStep : step
    Observation "*" --> "0..1" Meeting : meeting
```

> **Commentaire UML** : Le modèle compte 10 entités reliées par des associations unidirectionnelles orientées vers l'entité parente (`Internship`, `User`, `Student`, `Teacher`, `Company`). L'affectation de l'enseignant est portée par `Internship` afin d'autoriser plusieurs stages successifs pour un même étudiant (Initiation, Perfectionnement, PFE) avec des encadrants distincts.

#### 3.2.2 Couche Accès aux Données (`repository`)

```mermaid
classDiagram
    class JpaRepository~T, ID~ {
        <<interface>>
        +save(T) T
        +findById(ID) Optional~T~
        +findAll() List~T~
        +delete(T) void
        +count() long
    }
    class UserRepository {
        <<interface>>
        +findByEmailIgnoreCase(String) Optional~User~
        +existsByEmailIgnoreCase(String) boolean
    }
    class StudentRepository {
        <<interface>>
        +findWithUserById(Long) Optional~Student~
        +search(String, Pageable) Page~Student~
        +existsByStudentCodeIgnoreCase(String) boolean
    }
    class TeacherRepository {
        <<interface>>
        +findWithUserById(Long) Optional~Teacher~
        +search(String, Pageable) Page~Teacher~
        +existsByTeacherCodeIgnoreCase(String) boolean
    }
    class CompanyRepository {
        <<interface>>
        +search(String, Pageable) Page~Company~
        +existsByNameIgnoreCase(String) boolean
    }
    class InternshipRepository {
        <<interface>>
        +findWithDetailsById(Long) Optional~Internship~
        +findByTeacherUserIdOrderByStartDateDesc(Long) List~Internship~
        +findByStudentUserIdOrderByStartDateDesc(Long) List~Internship~
        +search(Status, Type, String, String, Pageable) Page~Internship~
        +countGroupedByStatus() List~Object[]~
        +countGroupedByType() List~Object[]~
        +countByTeacherIsNull() long
    }
    class InternshipStepRepository {
        <<interface>>
        +findByInternshipIdOrderByOrderIndexAsc(Long) List~InternshipStep~
        +countByInternshipIdAndStatus(Long, StepStatus) long
    }
    class MeetingRepository {
        <<interface>>
        +findByInternshipIdOrderByScheduledAtDesc(Long) List~Meeting~
        +countByStatus(MeetingStatus) long
    }
    class ProgressRepository {
        <<interface>>
        +findByInternshipIdOrderByDeclaredAtDesc(Long) List~Progress~
        +findFirstByInternshipIdOrderByDeclaredAtDesc(Long) Optional~Progress~
    }
    class DeliverableRepository {
        <<interface>>
        +findByInternshipIdOrderBySubmittedAtDesc(Long) List~Deliverable~
    }
    class ObservationRepository {
        <<interface>>
        +findByInternshipIdOrderByCreatedAtDesc(Long) List~Observation~
    }

    JpaRepository <|-- UserRepository
    JpaRepository <|-- StudentRepository
    JpaRepository <|-- TeacherRepository
    JpaRepository <|-- CompanyRepository
    JpaRepository <|-- InternshipRepository
    JpaRepository <|-- InternshipStepRepository
    JpaRepository <|-- MeetingRepository
    JpaRepository <|-- ProgressRepository
    JpaRepository <|-- DeliverableRepository
    JpaRepository <|-- ObservationRepository
```

> **Commentaire UML** : Chaque repository étend `JpaRepository` et déclare des méthodes de chargement détaillé annotées `@EntityGraph` (`findWithUserById`, `findWithDetailsById`) afin d'éviter toute `LazyInitializationException` lorsque `open-in-view` est désactivé. Les requêtes d'agrégation (`countGroupedByStatus`, `countGroupedByType`) délèguent les calculs statistiques au SGBD.

#### 3.2.3 Couche Métier & Sécurité (`service` & `security`)

```mermaid
classDiagram
    class InternshipAccessGuard {
        +requireCurrentUser() CustomUserDetails
        +assertCanRead(Internship)
        +assertAssignedTeacherOrAdmin(Internship)
        +assertAssignedTeacher(Internship)
        +assertOwnerStudent(Internship)
        +assertAdmin()
    }
    class InternshipService {
        <<interface>>
        +search(...) Page~InternshipSummaryDto~
        +findForCurrentTeacher() List~InternshipSummaryDto~
        +findForCurrentStudent() List~InternshipSummaryDto~
        +findDetailById(Long) InternshipDetailDto
        +create(InternshipRequestDto) InternshipDetailDto
        +update(Long, InternshipRequestDto) InternshipDetailDto
        +assignTeacher(Long, Long) InternshipDetailDto
        +delete(Long)
    }
    class InternshipServiceImpl
    class InternshipStepService {
        <<interface>>
        +findByInternship(Long) List~StepResponseDto~
        +create(Long, StepCreateRequestDto) StepResponseDto
        +submitByStudent(Long) StepResponseDto
        +validateByTeacher(Long, StepValidationRequestDto) StepResponseDto
        +delete(Long)
    }
    class InternshipStepServiceImpl
    class MeetingService {
        <<interface>>
        +findByInternship(Long) List~MeetingResponseDto~
        +create(Long, MeetingRequestDto) MeetingResponseDto
        +update(Long, MeetingRequestDto) MeetingResponseDto
        +delete(Long)
    }
    class MeetingServiceImpl
    class ProgressServiceImpl
    class DeliverableServiceImpl
    class ObservationServiceImpl
    class DashboardStatsServiceImpl

    InternshipService <|.. InternshipServiceImpl
    InternshipStepService <|.. InternshipStepServiceImpl
    MeetingService <|.. MeetingServiceImpl
    InternshipServiceImpl --> InternshipAccessGuard
    InternshipStepServiceImpl --> InternshipAccessGuard
    MeetingServiceImpl --> InternshipAccessGuard
    ProgressServiceImpl --> InternshipAccessGuard
    DeliverableServiceImpl --> InternshipAccessGuard
    ObservationServiceImpl --> InternshipAccessGuard
```

> **Commentaire UML** : L'injection systématique des interfaces (`InternshipService`, `InternshipStepService`, etc.) respecte le principe d'inversion de dépendance (**DIP**). La centralisation des vérifications d'affectation dans `InternshipAccessGuard` évite la duplication des règles de sécurité entre services et facilite le test unitaire avec Mockito.

#### 3.2.4 Couche Présentation (`controller.web` & `controller.api`)

```mermaid
classDiagram
    class HomeController
    class AuthController
    class AdminDashboardController
    class StudentWebController
    class TeacherWebController
    class CompanyWebController
    class InternshipWebController
    class TeacherSpaceWebController
    class StudentSpaceWebController

    class InternshipApiController
    class StepApiController
    class MeetingApiController
    class ProgressApiController
    class DeliverableApiController
    class ObservationApiController
    class StatsApiController

    class GlobalWebExceptionHandler {
        <<ControllerAdvice>>
    }
    class GlobalRestExceptionHandler {
        <<RestControllerAdvice>>
    }

    InternshipWebController --> InternshipService
    InternshipApiController --> InternshipService
    StepApiController --> InternshipStepService
    MeetingApiController --> MeetingService
    ProgressApiController --> ProgressService
    DeliverableApiController --> DeliverableService
    ObservationApiController --> ObservationService
    StatsApiController --> DashboardStatsService
    AdminDashboardController --> DashboardStatsService
```

> **Commentaire UML** : La cohabitation de deux gestionnaires d'exceptions cloisonnés par `basePackages` garantit qu'une même exception métier (`ResourceNotFoundException`, `ForbiddenAccessException`, `ConflictException`, `BusinessRuleException`) produit une vue HTML conviviale pour les routes SSR et une réponse JSON structurée (`ApiErrorResponse`) pour les routes REST.

### 3.3 Diagramme de déploiement Docker

```mermaid
flowchart TB
    Client["Navigateur Web (Bootstrap 5 + JS Fetch)"]

    subgraph DockerHost["Hote Docker / Docker Compose"]
        subgraph Net["Reseau interne bridge Docker"]
            App["Conteneur: internship-app<br/>Image: eclipse-temurin:21-jre-alpine<br/>JAR: internship-management-system<br/>Port interne: 8080 (non-root: spring)"]
            MySQL["Conteneur: internship-mysql<br/>Image: mysql:8.0 (utf8mb4)<br/>Port interne: 3306<br/>Healthcheck: mysqladmin ping"]
        end
        Vol[("Volume persistant: mysql_data<br/>/var/lib/mysql")]
    end

    Client -- "HTTP :8080 (HTML SSR + JSON CSR)" --> App
    App -- "JDBC mysql://mysql:3306/internship_db<br/>Flyway V1 + JPA validate" --> MySQL
    MySQL --- Vol
```

> **Commentaire UML** : Le déploiement repose sur deux conteneurs isolés dans un réseau Docker dédié. Le service `app` démarre uniquement lorsque le healthcheck de `mysql` passe à l'état `healthy` (`depends_on: condition: service_healthy`), évitant les erreurs de connexion au premier lancement. Le volume nommé `mysql_data` garantit la persistance des données entre les redémarrages ou reconstructions d'images (`docker compose down` sans `-v`).

### 3.4 Diagramme de séquence SSR — Création d'une entreprise par l'administrateur

```mermaid
sequenceDiagram
    actor Admin as Administrateur (ROLE_ADMIN)
    participant Nav as Navigateur
    participant Sec as Spring Security Filter Chain
    participant Ctrl as CompanyWebController
    participant Svc as CompanyServiceImpl
    participant Repo as CompanyRepository
    participant DB as MySQL 8
    participant TH as Moteur Thymeleaf

    Admin->>Nav: Remplit le formulaire /admin/companies/new et clique Enregistrer
    Nav->>Sec: POST /admin/companies (form-urlencoded + JSESSIONID + _csrf)
    Sec->>Sec: Verifie session, role ROLE_ADMIN et jeton CSRF
    Sec->>Ctrl: Dispatch vers create(@Valid CompanyForm, BindingResult)
    alt Erreurs de validation Bean Validation
        Ctrl->>TH: Retourne "admin/companies/form" + erreurs champ
        TH-->>Nav: 200 OK HTML (messages invalid-feedback)
    else Formulaire valide
        Ctrl->>Svc: create(form.toRequestDto())
        Svc->>Repo: existsByNameIgnoreCase(name)
        Repo->>DB: SELECT ... FROM companies WHERE LOWER(name) = ?
        DB-->>Repo: false
        Svc->>Repo: save(company)
        Repo->>DB: INSERT INTO companies (...)
        DB-->>Repo: Entity avec id genere
        Svc-->>Ctrl: CompanyResponseDto
        Ctrl-->>Nav: 302 Redirect /admin/companies (flash successMessage)
        Nav->>Ctrl: GET /admin/companies
        Ctrl->>TH: Rend "admin/companies/list"
        TH-->>Nav: 200 OK HTML complet avec message de succes
    end
```

> **Commentaire UML** : Ce scénario illustre le pattern classique **PRG (Post-Redirect-Get)** côté SSR. Il évite la double soumission du formulaire lors d'un rafraîchissement navigateur et affiche les erreurs métier/validation directement dans la vue HTML générée côté serveur.

### 3.5 Diagramme de séquence CSR — Validation d'une étape par l'enseignant affecté

```mermaid
sequenceDiagram
    actor Prof as Enseignant (ROLE_TEACHER)
    participant JS as internship-tracking.js
    participant Sec as Spring Security Filter Chain
    participant API as StepApiController
    participant Svc as InternshipStepServiceImpl
    participant Guard as InternshipAccessGuard
    participant Repo as InternshipStepRepository
    participant DB as MySQL 8

    Prof->>JS: Clique "Valider" sur l'etape #7 et saisit un commentaire
    JS->>Sec: PATCH /api/steps/7/validate (JSON + JSESSIONID + X-CSRF-TOKEN)
    Sec->>Sec: Verifie session, role ROLE_TEACHER et header X-CSRF-TOKEN
    Sec->>API: Dispatch vers validateByTeacher(7, @Valid StepValidationRequestDto)
    API->>Svc: validateByTeacher(7, dto)
    Svc->>Repo: findWithDetailsById(7)
    Repo->>DB: SELECT ... FROM internship_steps JOIN internships ...
    DB-->>Repo: Step + Internship
    Svc->>Guard: assertAssignedTeacher(internship)
    alt Enseignant non affecte
        Guard-->>API: ForbiddenAccessException
        API-->>JS: 403 Forbidden JSON (ApiErrorResponse)
        JS-->>Prof: Toast d'erreur sans recharger la page
    else Enseignant affecte
        Svc->>Svc: Met status=VALIDATED, validatedBy, validatedAt=now()
        Svc->>Repo: save(step)
        Repo->>DB: UPDATE internship_steps SET ...
        DB-->>Repo: OK
        Svc-->>API: StepResponseDto
        API-->>JS: 200 OK JSON (StepResponseDto)
        JS->>API: GET /api/internships/{id}/steps & GET /api/internships/{id}
        API-->>JS: JSON mis a jour
        JS-->>Prof: Met a jour le DOM (badge, compteur etapes, toast succes)
    end
```

> **Commentaire UML** : Contrairement au flux SSR, aucune page HTML n'est régénérée ni rechargée. L'authentification par session et la protection CSRF sont transportées respectivement par cookie `JSESSIONID` et en-tête `X-CSRF-TOKEN`. La double vérification (`@PreAuthorize("hasRole('TEACHER')")` + `InternshipAccessGuard.assertAssignedTeacher`) garantit qu'un enseignant ne peut valider que les étapes des étudiants qui lui sont réellement affectés.

---

## 4. Réalisation technique

### 4.1 Stack technique et compatibilité des versions

| Composant | Artefact / Outil | Version | Rôle |
| :--- | :--- | :--- | :--- |
| Langage | Java (JDK / Temurin) | `21 LTS` | Records, switch expressions, sécurité/performance |
| Framework | `spring-boot-starter-parent` | `3.5.16` | Socle auto-configuré et BOM de dépendances |
| Web / MVC | `spring-boot-starter-web` | géré (Spring `6.2.x`) | Contrôleurs MVC et REST |
| Persistance | `spring-boot-starter-data-jpa` | géré (Hibernate `6.6.53.Final`) | ORM et repositories |
| Validation | `spring-boot-starter-validation` | géré (Hibernate Validator `8.0.x`) | Validation déclarative DTO & formulaires |
| Sécurité | `spring-boot-starter-security` | géré (`6.5.11`) | AuthN, RBAC, CSRF, BCrypt |
| Moteur SSR | `spring-boot-starter-thymeleaf` + `thymeleaf-layout-dialect` | géré (`3.1.5.RELEASE` / `3.4.0`) | Gabarits HTML et héritage de layout |
| Base de données | `mysql-connector-j` / MySQL Server | `9.7.0` / `8.0` | Stockage relationnel persistant |
| Migrations | `flyway-core` + `flyway-mysql` | géré (`11.7.2`) | Évolution versionnée du schéma SQL |
| Documentation API | `springdoc-openapi-starter-webmvc-ui` | `2.10.3` | Spécification OpenAPI 3 et Swagger UI |
| Tests | `spring-boot-starter-test`, `spring-security-test`, `h2` | géré (`JUnit 5.12`, `Mockito 5.17`, `H2 2.3`) | Tests unitaires, JPA, MVC et sécurité |

### 4.2 Référentiel des endpoints REST

Tous les endpoints sont protégés par session authentifiée (`401 Unauthorized` JSON si non connecté) et en-tête `X-CSRF-TOKEN` pour les opérations `POST`, `PUT`, `PATCH`, `DELETE`.

| Méthode | URL | Accès | Description | Codes HTTP |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/stats/dashboard` | `ROLE_ADMIN` | Statistiques globales du tableau de bord | `200`, `401`, `403` |
| `GET` | `/api/internships` | `ROLE_ADMIN` | Recherche paginée (`status`, `type`, `academicYear`, `keyword`, `page`, `size`) | `200`, `401`, `403` |
| `GET` | `/api/internships/teacher/mine` | `ROLE_TEACHER` | Stages affectés à l'enseignant connecté | `200`, `401`, `403` |
| `GET` | `/api/internships/student/mine` | `ROLE_STUDENT` | Stages de l'étudiant connecté | `200`, `401`, `403` |
| `GET` | `/api/internships/{id}` | Admin / Prof affecté / Étudiant proprio | Détail synthétique d'un stage (compteur étapes + dernier %) | `200`, `401`, `403`, `404` |
| `POST` | `/api/internships` | `ROLE_ADMIN` | Crée un stage et génère 5 étapes standard (`RM-08`) | `201`, `400`, `401`, `403`, `404`, `409` |
| `PUT` | `/api/internships/{id}` | `ROLE_ADMIN` | Met à jour un stage (`RM-05`, `RM-06`, `RM-09`) | `200`, `400`, `401`, `403`, `404`, `409` |
| `PATCH` | `/api/internships/{id}/teacher` | `ROLE_ADMIN` | Affecte ou réaffecte un enseignant encadrant | `200`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/internships/{id}` | `ROLE_ADMIN` | Supprime un stage `PLANNED` ou `CANCELLED` (`RM-11`) | `204`, `400`, `401`, `403`, `404` |
| `GET` | `/api/internships/{internshipId}/steps` | Admin / Prof affecté / Étudiant proprio | Liste ordonnée des étapes | `200`, `401`, `403`, `404` |
| `POST` | `/api/internships/{internshipId}/steps` | Admin / Prof affecté | Ajoute une étape (`orderIndex` unique) | `201`, `400`, `401`, `403`, `409` |
| `PATCH` | `/api/steps/{stepId}/submit` | Étudiant proprio | Soumet une étape pour validation | `200`, `400`, `401`, `403`, `404` |
| `PATCH` | `/api/steps/{stepId}/validate` | Prof affecté | Valide (`VALIDATED`) ou renvoie (`NEEDS_REVISION`) | `200`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/steps/{stepId}` | Admin / Prof affecté | Supprime une étape | `204`, `401`, `403`, `404` |
| `GET` | `/api/internships/{internshipId}/meetings` | Admin / Prof affecté / Étudiant proprio | Liste des réunions de suivi | `200`, `401`, `403`, `404` |
| `POST` | `/api/internships/{internshipId}/meetings` | Prof affecté | Planifie une réunion future (15–240 min) | `201`, `400`, `401`, `403`, `404` |
| `PUT` | `/api/meetings/{meetingId}` | Prof affecté | Met à jour une réunion / compte rendu / statut | `200`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/meetings/{meetingId}` | Prof affecté | Supprime une réunion | `204`, `401`, `403`, `404` |
| `GET` | `/api/internships/{internshipId}/progress` | Admin / Prof affecté / Étudiant proprio | Historique des déclarations d'avancement | `200`, `401`, `403`, `404` |
| `POST` | `/api/internships/{internshipId}/progress` | Étudiant proprio | Déclare un avancement (0–100 %, `stepId` cohérent) | `201`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/progress/{progressId}` | Étudiant proprio | Supprime un avancement | `204`, `401`, `403`, `404` |
| `GET` | `/api/internships/{internshipId}/deliverables` | Admin / Prof affecté / Étudiant proprio | Liste des livrables déposés | `200`, `401`, `403`, `404` |
| `POST` | `/api/internships/{internshipId}/deliverables` | Étudiant proprio | Dépose un livrable (`http/https` uniquement) | `201`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/deliverables/{deliverableId}` | Étudiant proprio | Supprime un livrable | `204`, `401`, `403`, `404` |
| `GET` | `/api/internships/{internshipId}/observations` | Admin / Prof affecté / Étudiant proprio | Liste des observations / recommandations / alertes | `200`, `401`, `403`, `404` |
| `POST` | `/api/internships/{internshipId}/observations` | Prof affecté | Ajoute une observation (liée optionnellement à étape/réunion) | `201`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/observations/{observationId}` | Prof affecté | Supprime une observation | `204`, `401`, `403`, `404` |

#### Exemples de charges utiles JSON

**Requête `POST /api/internships` :**
```json
{
  "title": "Stage DevOps CI/CD",
  "description": "Automatisation Docker et GitHub Actions",
  "academicYear": "2026-2027",
  "internshipType": "PFE",
  "startDate": "2027-02-01",
  "endDate": "2027-06-30",
  "status": "PLANNED",
  "companySupervisorName": "Amine Mansour",
  "companySupervisorEmail": "amine@technova.example.tn",
  "studentId": 2,
  "teacherId": 1,
  "companyId": 1
}
```

**Réponse `200 OK` sur `GET /api/stats/dashboard` :**
```json
{
  "totalStudents": 3,
  "totalTeachers": 2,
  "totalCompanies": 3,
  "totalInternships": 2,
  "internshipsWithoutTeacher": 1,
  "totalMeetingsScheduled": 1,
  "totalSteps": 10,
  "validatedSteps": 1,
  "stepValidationRate": 10.0,
  "internshipsByStatus": {
    "PLANNED": 1,
    "IN_PROGRESS": 1,
    "COMPLETED": 0,
    "CANCELLED": 0
  },
  "internshipsByType": {
    "INITIATION": 0,
    "PERFECTIONNEMENT": 1,
    "PFE": 1
  }
}
```

**Réponse `400 Bad Request` (`ApiErrorResponse`) en cas d'erreur de validation :**
```json
{
  "timestamp": "2026-12-25T21:19:45.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Erreur de validation des donnees.",
  "path": "/api/internships",
  "fieldErrors": {
    "title": "Le titre du stage est obligatoire.",
    "academicYear": "Format attendu : YYYY-YYYY (ex. 2026-2027)."
  }
}
```

### 4.3 Persistance, validation et gestion centralisée des erreurs

- **Schéma Flyway `V1__init_schema.sql`** : 10 tables InnoDB `utf8mb4` avec clés primaires auto-incrémentées, clés étrangères typées (`RESTRICT` pour les référentiels `users`, `students`, `teachers`, `companies` ; `CASCADE` pour la composition `steps`/`meetings`/`progress`/`deliverables`/`observations` → `internships` ; `SET NULL` pour les liens optionnels), contraintes `CHECK` (`end_date > start_date`, `duration_minutes BETWEEN 15 AND 240`, `completion_percentage BETWEEN 0 AND 100`) et 7 index de performance.
- **Validation multicouche** : annotations Jakarta Bean Validation sur les `record` DTO (REST) et sur les `Form` backing objects (SSR), complétées par les vérifications métier transactionnelles dans `service.impl`.
- **Gestion d'erreurs cloisonnée** : `GlobalRestExceptionHandler` traduit chaque exception métier vers le code HTTP adapté (`404`, `400`, `409`, `403`, `500`) au format JSON sans fuite d'information interne ; `GlobalWebExceptionHandler` renvoie les templates `error/403.html`, `error/404.html` et `error/500.html` avec le code HTTP correspondant.

---

## 5. Collaboration et intégration

### 5.1 Répartition équilibrée du travail à trois

| Membre | Responsabilité | Dossiers principaux | Livrables |
| :--- | :--- | :--- | :--- |
| **Étudiant 1** | **SSR & Interface Web** | `controller/web/*`, `templates/*`, `static/css/*`, `GlobalWebExceptionHandler` | Authentification, layout & navigation par rôle, dashboard Admin, CRUD SSR complet, formulaires validés et pages hôtes CSR. |
| **Étudiant 2** | **API REST & Interface CSR** | `controller/api/*`, `dto/*`, `static/js/*`, `GlobalRestExceptionHandler` | 7 contrôleurs REST documentés Swagger, validation JSON, client `api.js` (CSRF + XSS safe), tableau de bord et suivi dynamique CSR. |
| **Étudiant 3** | **Métier, Persistance, Sécurité & Docker** | `entity/*`, `repository/*`, `service/*`, `mapper/*`, `security/*`, `config/*`, `db/migration/*`, `Dockerfile`, `docker-compose.yml` | Modèle JPA, Flyway `V1`, règles métier `RM-01`–`RM-20`, `SecurityConfig` + `InternshipAccessGuard`, `DataInitializer`, conteneurisation et tests de persistance. |

### 5.2 Contrats d'interface anti-conflits

1. **Contrat métier (`Étudiant 3 → 1 & 2`)** : les interfaces `*Service.java`, les `record` DTO et les 4 exceptions métier (`ResourceNotFoundException`, `BusinessRuleException`, `ConflictException`, `ForbiddenAccessException`) constituent le socle figé dès la première Pull Request vers `develop`.
2. **Contrat DOM / REST (`Étudiant 2 → 1`)** : les vues Thymeleaf exposent `meta[name="_csrf"]`, `meta[name="_csrf_header"]`, `#admin-stats-root` et `#tracking-root[data-internship-id][data-role]` ; les scripts JS n'ont donc aucune dépendance fragile à la structure interne des contrôleurs MVC.

### 5.3 Stratégie Git / GitHub & gestion des conflits

- **Branches** :
  - `main` : branche de livraison stable et démontrable (protégée, PR obligatoire).
  - `develop` : branche d'intégration continue de l'équipe.
  - Branches de fonctionnalités courtes : `feature/ssr-*`, `feature/api-*`, `feature/csr-*`, `feature/core-*`, `feature/docker-*`, `docs/*`, `fix/*`.
- **Conventions de commits (Conventional Commits)** : `feat(api): ...`, `feat(ssr): ...`, `feat(core): ...`, `fix(security): ...`, `test(service): ...`, `chore(docker): ...`, `docs(uml): ...`.
- **Revue de code** : chaque Pull Request vers `develop` requiert une relecture par un autre membre et un build `mvn test` vert.
- **Résolution des conflits** : synchronisation quotidienne par `git pull --rebase origin develop`, périmètres de fichiers disjoints par rôle, et résolution systématique sur la branche `feature/*` (jamais directement sur `main`).

---

## 6. Tests et déploiement

### 6.1 Stratégie de tests multi-niveaux

L'ensemble de la pyramide de tests est couvert grâce au profil `test` (`H2` en mode MySQL, `ddl-auto: create-drop`, `flyway.enabled: false`, `app.seed.enabled: false`).

| Niveau | Classe de test | Nb de tests | Scénarios positifs et négatifs vérifiés |
| :--- | :--- | :---: | :--- |
| **Contexte** | `InternshipManagementApplicationTests` | 1 | Chargement complet du contexte Spring Boot, Hibernate, Security et SpringDoc. |
| **Persistance (`@DataJpaTest`)** | `InternshipRepositoryTest` | 5 | Unicité email (`DataIntegrityViolationException`), chargement `@EntityGraph` et filtrage acteur, recherche paginée et agrégations stats, unicité `order_index`, persistance bout-en-bout étapes/réunions/avancements/livrables/observations. |
| **Unitaire (Mockito)** | `InternshipServiceImplTest` | 5 | Création + 5 étapes (`RM-08`), refus dates invalides (`RM-05`), refus second stage actif (`RM-06`), refus clôture incomplète (`RM-09`), refus suppression stage `IN_PROGRESS` (`RM-11`). |
| **Unitaire (Mockito)** | `StudentServiceImplTest` | 2 | Création atomique `User` + `Student` avec hash `BCrypt` (`RM-02`), refus suppression si étudiant référencé (`RM-10`). |
| **Unitaire Sécurité (Mockito)** | `TrackingSecurityAndRulesTest` | 4 | Refus enseignant non affecté (`RM-20`), lecture étudiant / refus validation (`RM-19`), validation étape par enseignant affecté (`RM-13`), refus lien étape d'un autre stage (`RM-16`). |
| **Intégration REST (`MockMvc`)** | `RestApiSecurityIntegrationTest` | 9 | `401` JSON non authentifié, `403` RBAC `/api/stats`, `200` stats admin, `403` sans CSRF, `201` création stage + 5 étapes, `400` Bean Validation (`fieldErrors`), `403` ownership enseignant/étudiant, `201`/`400` avancement et URL livrable, `403`/`200`/`201` validation étape, réunion et observation. |
| **Intégration SSR (`MockMvc`)** | `WebMvcSecurityIntegrationTest` | 5 | Rendu `/login` (`200`), redirection non authentifié vers `/login` (`302`), rendu de toutes les vues admin (`200`), soumission formulaire entreprise avec CSRF (`302`), rendu et blocage RBAC/ownership des espaces enseignant et étudiant (`200`/`403`). |
| **Total** | **7 classes de tests** | **31** | **31 réussis · 0 échec · 0 erreur** |

### 6.2 Configuration Docker & procédure d'installation

1. **Image applicative (`Dockerfile`)** : build multi-stage utilisant `maven:3.9.9-eclipse-temurin-21` pour compiler le JAR puis `eclipse-temurin:21-jre-alpine` pour l'exécution sous un utilisateur système non privilégié (`spring`). Le contexte de build est allégé par `.dockerignore`.
2. **Orchestration (`docker-compose.yml`)** :
   - Service `mysql` (`mysql:8.0`, encodage `utf8mb4`, volume persistant `mysql_data`, healthcheck `mysqladmin ping`).
   - Service `app` (profil `docker`, `depends_on: mysql: condition: service_healthy`, port exposé `8080`, configuration externalisée via `.env`).
3. **Procédure d'installation et de lancement** :
   ```bash
   cp .env.example .env
   docker compose up --build
   ```
   Vérification post-déploiement :
   - Ouvrir `http://localhost:8080` et se connecter avec `admin@iit.tn` / `admin123`.
   - Vérifier la mise à jour dynamique CSR des statistiques (`Actualiser (CSR)`).
   - Se connecter avec `salma.trabelsi@iit.tn` / `prof123`, ouvrir le stage d'Ahmed Ben Ali, valider une étape et planifier une réunion.
   - Se connecter avec `ahmed.benali@iit.tn` / `etu123`, vérifier l'observation reçue, déclarer un avancement et déposer un lien de livrable.
   - Consulter `http://localhost:8080/swagger-ui.html` (authentifié) pour tester les endpoints REST.

### 6.3 Limites connues et perspectives d'évolution

- **Upload physique de livrables** : actuellement limité aux URL sécurisées (`http/https`) ; une évolution naturelle consiste à ajouter un stockage de fichiers PDF sur volume Docker ou S3/MinIO avec contrôle MIME et antivirus.
- **Notifications automatiques** : envoi d'emails (`spring-boot-starter-mail`) lors de l'affectation d'un encadrant, de la planification d'une réunion ou de la demande de révision d'une étape.
- **Export PDF** : génération automatique des fiches d'encadrement et bilans de stage pour le jury de soutenance.
- **Pipeline CI/CD** : ajout d'un workflow GitHub Actions exécutant `mvn test` et vérifiant la construction de l'image Docker à chaque Pull Request.

### 6.4 Trame recommandée pour la vidéo de démonstration (3–5 min)

1. Présentation rapide du sujet et de l'architecture hybride SSR/CSR + diagramme de déploiement (30 s).
2. Lancement via `docker compose up --build` et présentation de la base MySQL/Flyway (30 s).
3. Parcours **Admin** : connexion, tableau de bord SSR/CSR, création entreprise/stage et affectation d'enseignant (1 min).
4. Parcours **Enseignant** : consultation de son étudiant affecté, planification de réunion, observation et validation d'étape sans rechargement (1 min).
5. Parcours **Étudiant** : déclaration d'avancement, dépôt de livrable, consultation des observations et démonstration d'un blocage `403` sur un autre stage (1 min).
6. Swagger UI + résultats des 31 tests automatisés `mvn test` (30 s).

