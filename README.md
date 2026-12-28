# Internship Management System

Application universitaire de **gestion des stages et du suivi des étudiants** réalisée dans le cadre du module *Architectures logicielles évoluées : Framework Spring* (IIT — Université Nord Américaine privée, A.U. 2026/2027).

## 1. Architecture & Stack Technique

- **Backend** : Java 21, Spring Boot `3.5.16`, Spring MVC, Spring Data JPA (Hibernate `6.6.x`), Spring Security `6.5.x`, Jakarta Bean Validation
- **SSR (Server-Side Rendering)** : Thymeleaf + Thymeleaf Layout Dialect + Bootstrap 5.3.3 + Bootstrap Icons
- **CSR (Client-Side Rendering)** : API REST JSON (`@RestController`) + JavaScript (`fetch` + protection CSRF + mise à jour DOM dynamique) + OpenAPI/Swagger UI (`springdoc-openapi 2.10.3`)
- **Base de données & Migrations** : MySQL 8.0 + Flyway (`V1__init_schema.sql`), H2 en mémoire pour les tests
- **Tests** : JUnit 5, Mockito, AssertJ, `@DataJpaTest`, `@SpringBootTest`, `MockMvc`, Spring Security Test
- **Déploiement** : Docker (multi-stage build), Docker Compose (volume persistant MySQL + healthcheck)

### Intégration hybride SSR / CSR
- **SSR (Spring MVC + Thymeleaf)** : authentification, navigation selon le rôle, layout commun, CRUD administrateur (étudiants, enseignants, entreprises, stages) et formulaires avec validation serveur.
- **CSR (REST API + JavaScript)** : actualisation des statistiques du tableau de bord admin (`/api/stats/dashboard`) et suivi dynamique des stages sans rechargement complet (étapes, avancements, livrables, réunions, observations).
- **Sécurité unifiée** : session Spring Security (`JSESSIONID`), hachage `BCrypt`, protection CSRF active (balises `<meta name="_csrf">` consommées par `static/js/api.js`), contrôle d'accès par rôle (`ROLE_ADMIN`, `ROLE_TEACHER`, `ROLE_STUDENT`) et par affectation (`InternshipAccessGuard`).

### Patterns de conception
- **Factory Method** (`InternshipStepFactory`) : construit les cinq étapes standard et calcule leurs échéances à la création d'un stage.
- **Specification** (`InternshipSpecifications`) : compose les filtres de recherche des stages (statut, type, année et mot-clé) avec Spring Data JPA.
- **Strategy** (`InternshipStatusStrategy`) : applique les règles de création, de clôture et de suppression selon le statut du stage.
- **Observer** (événements Spring) : publie les affectations et réunions après commit ; `InternshipNotificationObserver` les observe. Le listener journalise actuellement les événements, prêt à être relié à un service de notification.
- **Adapter** (`DeliverableStorageAdapter`) : isole la gestion des ressources livrables. L'adaptateur actuel conserve les URL HTTP/HTTPS ; un stockage disque ou S3 pourra fournir une autre implémentation.

## 2. Comptes de démonstration

Lors du premier démarrage (profils `dev` ou `docker` avec `APP_SEED_ENABLED=true`), `DataInitializer` crée automatiquement un jeu de données complet :

| Rôle | Email | Mot de passe | Périmètre |
| :--- | :--- | :--- | :--- |
| **Administrateur** | `admin@iit.tn` | `admin123` | Accès complet + statistiques globales |
| **Enseignant 1** | `salma.trabelsi@iit.tn` | `prof123` | Stage PFE d'Ahmed Ben Ali |
| **Enseignant 2** | `karim.ayari@iit.tn` | `prof123` | Aucun stage affecté initialement |
| **Étudiant 1** | `ahmed.benali@iit.tn` | `etu123` | Son stage PFE chez TechNova Solutions |
| **Étudiant 2** | `lina.gharbi@iit.tn` | `etu123` | Stage planifié (en attente d'enseignant) |

## 3. Lancement avec Docker Compose (recommandé)

### Prérequis
- Docker Desktop (ou Docker Engine + Docker Compose v2)

### Démarrage
```bash
cp .env.example .env
# (Optionnel) Modifier les mots de passe dans .env
docker compose up --build
```

L'application attend automatiquement que MySQL 8 soit `healthy`, exécute la migration Flyway `V1__init_schema.sql`, initialise les données de démonstration puis expose :
- **Interface web** : http://localhost:8080
- **Swagger UI (authentifié)** : http://localhost:8080/swagger-ui.html

### Arrêt
```bash
# Arrêt simple (les données MySQL sont conservées dans le volume mysql_data)
docker compose down

# Arrêt + suppression complète des données
docker compose down -v
```

## 4. Lancement en local (sans Docker)

### Prérequis
- Java 21 JDK
- Maven 3.9+
- MySQL 8.0 démarré avec une base `internship_db`

### Exécution
```bash
export DB_URL="jdbc:mysql://localhost:3306/internship_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8"
export DB_USERNAME="root"
export DB_PASSWORD="your_password"
mvn spring-boot:run
```

Sous Windows PowerShell :
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_password"
mvn spring-boot:run
```

## 5. Exécution des tests

Les tests utilisent **H2 en mode MySQL** et ne nécessitent aucune instance MySQL externe :

```bash
mvn test
```

Classes de tests incluses (31 scénarios) :
- `InternshipManagementApplicationTests` — démarrage du contexte Spring Boot
- `InternshipRepositoryTest` — tests `@DataJpaTest` des entités, contraintes SQL et requêtes
- `InternshipServiceImplTest` — tests unitaires Mockito (`RM-05`, `RM-06`, `RM-08`, `RM-09`, `RM-11`)
- `StudentServiceImplTest` — tests unitaires Mockito (`RM-02`, `RM-10`)
- `TrackingSecurityAndRulesTest` — contrôle d'accès et règles `RM-13`, `RM-16`, `RM-19`, `RM-20`
- `RestApiSecurityIntegrationTest` — tests `MockMvc` REST (`401`, `403`, CSRF, `400`, `201`, `200`)
- `WebMvcSecurityIntegrationTest` — tests `MockMvc` SSR (login, vues admin/enseignant/étudiant, RBAC)

## 6. Organisation du code & Documentation

- `src/main/java/com/iit/internship/` : `config`, `security`, `entity`, `repository`, `dto`, `mapper`, `exception`, `service`, `controller/web`, `controller/api`
- `src/main/resources/db/migration/V1__init_schema.sql` : schéma SQL Flyway
- `src/main/resources/templates/` : vues Thymeleaf (SSR)
- `src/main/resources/static/` : CSS & JavaScript CSR (`api.js`, `admin-dashboard.js`, `internship-tracking.js`)
- `docs/RAPPORT_ARCHITECTURE.md` : rapport d'architecture complet et diagrammes UML commentés

## 7. Travail collaboratif à trois (Git / GitHub)

- **Étudiant 1** : SSR, Thymeleaf, contrôleurs MVC (`controller/web`, `templates`, `static/css`)
- **Étudiant 2** : API REST, DTO, interface CSR (`controller/api`, `dto`, `static/js`, `GlobalRestExceptionHandler`)
- **Étudiant 3** : Entités JPA, repositories, services, sécurité, Flyway, Docker et tests (`entity`, `repository`, `service`, `mapper`, `security`, `config`, `Dockerfile`, `docker-compose.yml`)

Stratégie de branches : `main` (stable) ← `develop` (intégration) ← `feature/<domaine>-<module>`. Chaque fusion passe par une **Pull Request** avec revue par un pair et build Maven vert (`mvn test`).

