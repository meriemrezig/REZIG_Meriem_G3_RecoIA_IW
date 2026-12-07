# Guide de soutenance et d'évolution du code

Les chemins Java sont relatifs à `backend/<service>/src/main/java/com/recoia/<nom>/`.

## 1. Comprendre chaque partie

### Services techniques
- **Réalisé** : configuration centralisée, annuaire Eureka, passerelle sécurisée.
- **Fichiers** : `config-repo/*.yml`, `api-gateway/.../config/SecurityConfig.java`.
- **Échanges** : au démarrage, chaque service demande sa configuration (8888) puis s'enregistre (8761) ;
  la passerelle résout `lb://nom-du-service` grâce à Eureka.
- **Test** : <http://localhost:8888/catalog-service/default>, <http://localhost:8761>.

### user-service
- **Réalisé** : inscription, connexion, JWT, profil, changement de mot de passe.
- **Fichiers** : `controller/AuthController`, `service/AuthService`, `service/JwtService`,
  `entity/User`, `grpc/UserGrpcEndpoint`.
- **Échanges** : REST pour le frontend ; serveur gRPC 9091.
- **Test** : `mvn -f backend\pom.xml test -pl user-service -am`.

### catalog-service
- **Réalisé** : CRUD, catégories, recherche filtrée et paginée, images, import.
- **Fichiers** : `service/FormationService`, `repository/FormationSpecifications`,
  `service/ImportService`, `util/CsvParser`, `service/ImageStorageService`.
- **Échanges** : REST ; serveur gRPC 9092.
- **Test** : `mvn -f backend\pom.xml test -pl catalog-service -am`.

### interaction-service
- **Réalisé** : consultations, notes, favoris, feedbacks, statistiques d'activité.
- **Fichiers** : `service/InteractionService`, `service/InteractionStatsService`, `client/CatalogClient`.
- **Échanges** : appelle catalog en gRPC pour vérifier qu'une formation existe ; serveur 9093.
- **Test** : `mvn -f backend\pom.xml test -pl interaction-service -am`.

### recommendation-service
- **Réalisé** : moteur hybride basé sur le contenu, historique, formations similaires.
- **Fichiers** : `engine/RecommendationEngine`, `engine/TfIdfModel`, `engine/EngineWeights`,
  `client/RemoteDataClient`, `service/RecommendationService`.
- **Échanges** : clients gRPC de user, catalog et interaction ; serveur 9094.
- **Test** : `mvn -f backend\pom.xml test -pl recommendation-service -am`.

### analytics-service
- **Réalisé** : requêtes GraphQL, relevés quotidiens ou à la demande.
- **Fichiers** : `resources/graphql/analytics.graphqls`, `controller/AnalyticsGraphQlController`,
  `service/AnalyticsService`.
- **Échanges** : GraphQL pour l'administrateur ; clients gRPC des quatre autres services.
- **Test** : <http://localhost:8085/graphiql>.

### Frontend
Voir [architecture frontend](architecture/frontend.md). **Test** : `npm start` puis les scénarios du README.

## 2. Questions probables

**Pourquoi un serveur de configuration ?** Modifier une valeur à un seul endroit, sans recompiler.

**Que se passe-t-il si un service tombe ?** Les autres continuent ; les fonctions qui en dépendent
répondent par une erreur (503) que l'interface affiche avec un bouton « Réessayer ».

**Pourquoi TF-IDF ?** Un mot fréquent dans une formation mais rare dans le catalogue la caractérise.
La partie IDF réduit le poids des mots présents partout.

**Pourquoi le cosinus ?** Il compare la direction des vecteurs, pas leur longueur : un profil court
peut être très proche d'une longue description.

**Est-ce de l'intelligence artificielle ?** C'est un système de recommandation par filtrage basé sur
le contenu (recherche d'information et apprentissage des préférences par pondération). Il n'y a pas
d'apprentissage profond ; les limites sont les synonymes et la sémantique.

**Pourquoi pas de filtrage collaboratif ?** Avec une trentaine d'étudiants les données seraient trop
rares ; l'approche par contenu fonctionne dès l'inscription.

**Comment un feedback agit-il ?** « Ne me convient pas » exclut la formation et pénalise les formations
proches ; « Me convient » les favorise. La liste est recalculée à la demande suivante.

**Pourquoi vérifier le JWT deux fois ?** La passerelle protège l'entrée ; les services restent protégés
si on les appelle directement.

## 3. Ajouter une fonctionnalité

### Exemple A : un champ « formation certifiante »

1. **Base** : exécuter sur `catalog_db`, et ajouter à `database/init/02_catalog_db.sql` :
   ```sql
   ALTER TABLE formations ADD COLUMN IF NOT EXISTS certifying BOOLEAN NOT NULL DEFAULT FALSE;
   ```
2. **Entité** `catalog/entity/Formation.java` :
   ```java
   @Column(nullable = false)
   private boolean certifying;
   ```
3. **Entrée** `dto/FormationRequest.java` : ajouter `Boolean certifying` (type objet : le champ peut manquer).
4. **Service** `service/FormationService.java`, méthode `apply` :
   ```java
   formation.setCertifying(Boolean.TRUE.equals(request.certifying()));
   ```
5. **Sortie** `dto/FormationResponse.java` : ajouter `boolean certifying`. MapStruct le remplit seul.
6. **Angular** `core/models.ts`, interface `Formation` : `certifying: boolean;`.
7. **Formulaire** `pages/admin/formation-form.ts` : ajouter `certifying: [false],` au groupe et
   `MatCheckboxModule` aux imports. Dans le `.html` :
   ```html
   <mat-checkbox formControlName="certifying">Formation certifiante</mat-checkbox>
   ```
8. **Affichage** `pages/student/formation-detail.html` :
   ```html
   @if (f.certifying) { <span class="tag">Certifiante</span> }
   ```
9. Recompiler (`mvn ... clean package`), redémarrer catalog-service.

### Exemple B : un nouveau point d'accès REST

Repository (méthode de requête) → Service (règle) → Controller (`@GetMapping`) → vérifier la règle de
sécurité dans `config/SecurityConfig` du service **et** de la passerelle → méthode dans
`core/api/*.service.ts` → affichage dans la page.

### Exemple C : un nouvel indicateur GraphQL

1. `analytics.graphqls` : ajouter `totalFavorites: Int!` dans `type Query`.
2. `AnalyticsGraphQlController` : méthode `@QueryMapping` du même nom.
3. `AnalyticsService` : calcul à partir de `PlatformDataClient`.
4. `core/api/analytics.service.ts` : ajouter le champ à la requête et au type.

### Exemple D : une nouvelle méthode gRPC

1. Déclarer messages et `rpc` dans le `.proto`.
2. `mvn -f backend\pom.xml clean install -DskipTests` (les classes sont générées).
3. Implémenter la méthode dans le `grpc/...GrpcEndpoint` du service appelé.
4. L'appeler depuis le `client/...` du service appelant.

### Exemple E : changer le comportement du moteur

Modifier les poids dans `engine/EngineWeights.defaults()`, puis relancer les tests du moteur.
Les tests décrivent les comportements attendus.
