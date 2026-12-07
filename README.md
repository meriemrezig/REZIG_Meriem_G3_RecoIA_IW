# RecoIA

Plateforme de recommandation de formations pour les étudiants : microservices Spring Boot, REST, gRPC,
GraphQL, moteur TF-IDF et similarité cosinus, interface Angular.

Projet individuel du module Ingénierie Web.

- [Architecture backend](docs/architecture/backend.md)
- [Architecture frontend](docs/architecture/frontend.md)
- [Guide de soutenance et d'évolution du code](docs/guide-soutenance.md)
- [État des vérifications](docs/etat-verification.md) (à lire avant la première exécution)

## 1. Vue d'ensemble

| Composant | Rôle | Port HTTP | Port gRPC | Base |
|---|---|---|---|---|
| config-service | Configuration centralisée (`config-repo/`) | 8888 | | |
| discovery-service | Annuaire Eureka | 8761 | | |
| api-gateway | Entrée unique, CORS, JWT, rôles | 8080 | | |
| user-service | Inscription, connexion, JWT, profils | 8081 | 9091 | user_db |
| catalog-service | Formations, images, recherche, import | 8082 | 9092 | catalog_db |
| interaction-service | Consultations, notes, favoris, feedbacks | 8083 | 9093 | interaction_db |
| recommendation-service | Moteur de recommandation | 8084 | 9094 | reco_db |
| analytics-service | Statistiques (GraphQL) | 8085 | | analytics_db |
| recoia-angular | Interface web | 4200 | | |

Versions : Java 21, Spring Boot 4.0.10, Spring Cloud 2025.1.3, grpc-java 1.76.0, Angular 21.

## 2. Prérequis (Windows)

| Outil | Version | Vérification |
|---|---|---|
| JDK | 21 | `java -version` |
| Maven | 3.9.x | `mvn -version` (doit afficher Java 21) |
| Node.js | 22.12 ou plus récent (ou 20.19+) | `node -v` |
| PostgreSQL | 16 ou plus récent (ou Docker, voir §8) | `psql --version` |
| Git | toute version récente | `git --version` |

Extensions VS Code utiles : *Extension Pack for Java*, *Spring Boot Extension Pack*,
*Angular Language Service*, *REST Client*.

## 3. Installation et démarrage

Toutes les commandes se lancent dans PowerShell, depuis le dossier `RecoIA`.

### Étape 1 : créer les bases et charger les données

```powershell
powershell -ExecutionPolicy Bypass -File scripts\init-db.ps1
```

Le script demande le mot de passe de l'utilisateur `postgres`. Il crée le rôle `recoia`
(mot de passe `recoia`, développement uniquement), les cinq bases, les tables et les données de démonstration.
Il peut être relancé : les données de démonstration sont alors réinitialisées.

### Étape 2 : compiler le backend

```powershell
mvn -f backend\pom.xml clean install -DskipTests
```

La première compilation télécharge les dépendances (quelques minutes).
`recoia-grpc-contracts` génère à ce moment les classes Java à partir des fichiers `.proto`.

### Étape 3 : démarrer les services

Automatiquement (une fenêtre par service, dans le bon ordre) :

```powershell
powershell -ExecutionPolicy Bypass -File scripts\start-all.ps1
```

Ou à la main, **un terminal par ligne**, dans cet ordre, en attendant que chaque service affiche `Started ...` :

```powershell
mvn -f backend\config-service\pom.xml spring-boot:run          # 1
mvn -f backend\discovery-service\pom.xml spring-boot:run       # 2
mvn -f backend\user-service\pom.xml spring-boot:run            # 3
mvn -f backend\catalog-service\pom.xml spring-boot:run         # 4
mvn -f backend\interaction-service\pom.xml spring-boot:run     # 5
mvn -f backend\recommendation-service\pom.xml spring-boot:run  # 6
mvn -f backend\analytics-service\pom.xml spring-boot:run       # 7
mvn -f backend\api-gateway\pom.xml spring-boot:run             # 8
```

Le démarrage manuel d'un module suppose que l'étape 2 a été faite avec `install`
(le module des contrats gRPC doit être dans le dépôt Maven local).

Vérifications : <http://localhost:8888/user-service/default> affiche la configuration ;
<http://localhost:8761> liste les services enregistrés.

### Étape 4 : démarrer Angular

```powershell
cd frontend\recoia-angular
npm ci
npm start
```

Ouvrir <http://localhost:4200>.

### Arrêter

```powershell
powershell -ExecutionPolicy Bypass -File scripts\stop-all.ps1
```

## 4. Comptes de démonstration

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | `admin@recoia.dz` | `Admin@2026` |
| Administrateur | `admin2@recoia.dz` | `Admin@2026` |
| Étudiante (data science) | `data@recoia.dz` | `Etudiant@2026` |
| Étudiant (web) | `web@recoia.dz` | `Etudiant@2026` |
| Étudiante (cybersécurité) | `cyber@recoia.dz` | `Etudiant@2026` |

Les 31 autres étudiants ont une adresse `prenom.nom@etu.recoia.dz` et le même mot de passe étudiant.
La base ne contient que des empreintes BCrypt.

Données chargées : 34 étudiants, 2 administrateurs, 9 catégories, 64 formations, 480 consultations,
136 notes, 68 favoris, 170 feedbacks, 8 relevés statistiques. Les établissements sont fictifs.

## 5. Vérifier les fonctionnalités

### Scénario étudiant (compte `data@recoia.dz`)

1. Tableau de bord : compteurs, trois meilleures recommandations, formations consultées.
2. Catalogue : rechercher « python », filtrer par niveau, changer de page.
3. Ouvrir une formation : la consultation est enregistrée ; noter, commenter, ajouter en favori.
4. Mes recommandations : ouvrir « Comment ce score est calculé », répondre « Ne me convient pas ».
   La formation disparaît et la liste est recalculée.
5. Se connecter avec `cyber@recoia.dz` : la liste est différente.
6. Mon profil : modifier les compétences, enregistrer, revenir aux recommandations.

### Scénario administrateur (compte `admin@recoia.dz`)

1. Tableau de bord (GraphQL) : indicateurs, acceptées et rejetées, plus consultées et recommandées.
2. « Recalculer les recommandations ».
3. Formations : ajouter (avec image), modifier, supprimer.
4. Importer `tests\donnees\formations.csv` : 2 formations importées, 1 ligne refusée avec sa raison.
5. Statistiques : catégories, évolution, « Enregistrer un relevé ».

### Test automatique de bout en bout

Avec tous les services démarrés (Python 3 requis, aucune bibliothèque) :

```powershell
python tests\smoke_test.py
```

Le fichier `tests/api.http` permet de jouer les requêtes une par une avec l'extension *REST Client*.

### Contrôler la sécurité à la main

```powershell
$body = '{"email":"data@recoia.dz","password":"Etudiant@2026"}'
$login = Invoke-RestMethod http://localhost:8080/api/auth/login -Method Post -ContentType "application/json" -Body $body
$h = @{ Authorization = "Bearer $($login.token)" }

Invoke-RestMethod "http://localhost:8080/api/recommendations/me?limit=3" -Headers $h   # 200
curl.exe -i http://localhost:8080/api/users/me                                          # 401
curl.exe -i -X DELETE -H "Authorization: Bearer $($login.token)" http://localhost:8080/api/catalog/formations/1   # 403
```

## 6. API

### REST (toujours via la passerelle `http://localhost:8080`)

| Méthode et chemin | Accès |
|---|---|
| `POST /api/auth/register`, `POST /api/auth/login` | public |
| `GET /api/users/me`, `PUT /api/users/me`, `PUT /api/users/me/password` | connecté |
| `GET /api/catalog/public/highlights`, `GET /api/catalog/images/{nom}` | public |
| `GET /api/catalog/formations` (`search`, `categoryId`, `level`, `modality`, `maxDuration`, `sort`, `page`, `size`) | connecté |
| `GET /api/catalog/formations/{id}`, `GET /api/catalog/formations/by-ids?ids=1,2`, `GET /api/catalog/categories` | connecté |
| `POST /api/catalog/formations`, `PUT` et `DELETE /api/catalog/formations/{id}` | ADMIN |
| `POST /api/catalog/categories`, `POST /api/catalog/images`, `POST /api/catalog/import` | ADMIN |
| `GET /api/interactions/me`, `GET /api/interactions/ratings/{id}/summary` | ETUDIANT |
| `POST /api/interactions/consultations/{id}` | ETUDIANT |
| `PUT` et `DELETE /api/interactions/ratings/{id}`, `/favorites/{id}`, `/feedbacks/{id}` | ETUDIANT |
| `GET /api/recommendations/me?limit=`, `/me/history`, `/similar/{id}` | ETUDIANT |
| `POST /api/recommendations/admin/refresh` | ADMIN |
| `POST /api/analytics/graphql` | ADMIN |

La suppression d'une formation l'archive (`active = false`) pour conserver l'historique.

### gRPC (communications internes, contrats dans `backend/recoia-grpc-contracts/src/main/proto`)

| Appelant | Appelé | Méthodes |
|---|---|---|
| interaction-service | catalog (9092) | `GetFormationsByIds` |
| recommendation-service | user (9091) | `GetStudentProfile`, `ListStudentIds` |
| recommendation-service | catalog (9092) | `ListActiveFormations`, `GetFormationsByIds` |
| recommendation-service | interaction (9093) | `GetUserInteractions`, `GetFormationRatings` |
| analytics-service | user, catalog, interaction, recommendation | `CountStudents`, `CountActiveFormations`, `ListActiveFormations`, `GetFormationsByIds`, `GetGlobalStats`, `GetRecommendationStats` |

Chaque appel porte un jeton interne partagé (`GRPC_TOKEN`) ; sans lui le serveur répond `UNAUTHENTICATED`.
Les canaux sont en clair (sans TLS), ce qui convient à une exécution locale.

### GraphQL

Via la passerelle : `POST /api/analytics/graphql`. Interface d'essai : <http://localhost:8085/graphiql>
(ajouter dans l'onglet *Headers* : `{"Authorization": "Bearer <jeton administrateur>"}`).

```graphql
query {
  platformStats {
    totalStudents totalFormations acceptedRecommendations rejectedRecommendations acceptanceRate
  }
  topViewedFormations(limit: 5) { title category count }
  topRecommendedFormations(limit: 5) { title count }
  categoryStats { category formations consultations }
}

mutation { captureSnapshot { capturedAt totalStudents } }
```

Schéma complet : `backend/analytics-service/src/main/resources/graphql/analytics.graphqls`.

## 7. Moteur de recommandation

Code : `backend/recommendation-service/src/main/java/com/recoia/recommendation/engine/`
(Java pur, sans Spring, donc testable seul).

1. **Prétraitement** (`TextPreprocessor`) : minuscules, suppression des accents et des mots vides,
   conservation de termes techniques (C++, C#, .NET).
2. **TF-IDF** (`TfIdfModel`) : `tf = 1 + ln(occurrences)`, `idf = ln((1 + N) / (1 + df)) + 1`,
   vecteurs normalisés (norme L2). Pondération des champs d'une formation : titre ×3, mots-clés ×3,
   catégorie ×2, description ×1. Profil : compétences ×3, intérêts ×3, catégories préférées ×2,
   objectif, filière et parcours ×1.
3. **Similarité cosinus** (`CosineSimilarity`) : produit scalaire des deux vecteurs normalisés.
4. **Score hybride** (`RecommendationEngine`, poids dans `EngineWeights`), borné entre 0 et 1 :

| Terme | Poids | Signification |
|---|---|---|
| `min(1, cos / 0,50)` | +0,70 | proximité entre le profil et la formation |
| proximité avec les favoris | +0,15 | |
| proximité avec les formations notées 4 ou 5 | +0,10 | |
| proximité avec les « Me convient » | +0,15 | |
| proximité avec les rejets | −0,35 | « Ne me convient pas » ou note ≤ 2 |
| niveau, modalité, durée souhaités | +0,06 / +0,03 / +0,02 | |
| note moyenne des étudiants | +0,05 | |
| formation déjà consultée ou connue | −0,12 | évite de reproposer toujours les mêmes |

Une formation rejetée explicitement, ou notée 1 ou 2, est exclue de la liste.
Le seuil 0,50 est un calibrage : un cosinus de 0,50 entre un profil court et une description longue
est déjà une très forte correspondance.

La liste (12 formations au plus) est recalculée à chaque demande, puis enregistrée dans `reco_db`
(historique et statistiques). Chaque recommandation expose son score, le cosinus, le détail des termes
et les mots communs : l'interface les affiche.

Limites connues : approche lexicale (pas de synonymes ni de sémantique) ; recalcul complet à chaque
appel, adapté à quelques milliers de formations au plus.

## 8. PostgreSQL avec Docker (facultatif)

À la place d'une installation locale :

```powershell
docker compose up -d
docker compose logs -f postgres     # attendre la fin du chargement
docker compose down -v              # tout effacer pour repartir de zéro
```

Si un PostgreSQL local occupe déjà le port 5432 : `$env:POSTGRES_PORT="5433"` avant `docker compose up -d`,
puis définir `USER_DB_URL`, `CATALOG_DB_URL`, `INTERACTION_DB_URL`, `RECO_DB_URL` et `ANALYTICS_DB_URL`
(par exemple `jdbc:postgresql://localhost:5433/user_db`) dans les terminaux des services.

## 9. Configuration

| Variable | Valeur par défaut |
|---|---|
| `DB_USERNAME`, `DB_PASSWORD` | `recoia`, `recoia` |
| `USER_DB_URL` ... `ANALYTICS_DB_URL` | `jdbc:postgresql://localhost:5432/<base>` |
| `JWT_SECRET` | secret de développement (32 caractères au moins) |
| `GRPC_TOKEN` | jeton de développement |
| `CONFIG_SERVER_URL` | `http://localhost:8888` |
| `CONFIG_REPO` | dossier `config-repo/` |
| `EUREKA_URL`, `EUREKA_INSTANCE_HOST` | `http://localhost:8761/eureka/`, `localhost` |
| `CORS_ORIGINS` | `http://localhost:4200` |
| `UPLOAD_DIR` | `uploads` (images envoyées) |
| `GRPC_USER_ADDRESS` ... `GRPC_RECOMMENDATION_ADDRESS` | `localhost:9091` ... `localhost:9094` |

L'adresse de l'API côté Angular est dans `src/environments/environment.ts`.
Les secrets par défaut sont réservés au développement local.

## 10. Tests

```powershell
mvn -f backend\pom.xml clean verify                                      # tous les tests backend (base H2 en mémoire)
mvn -f backend\pom.xml test -pl recommendation-service -am               # moteur de recommandation
cd frontend\recoia-angular ; npm run build                               # compilation Angular
```

## 11. Dépannage

| Symptôme | Cause probable et solution |
|---|---|
| Un service s'arrête avec `ConfigClientFailFastException` ou « connection refused 8888 » | config-service n'est pas démarré. |
| La passerelle répond 503 | Le service n'est pas encore enregistré : attendre 20 à 30 s, vérifier <http://localhost:8761>. |
| `password authentication failed for user "recoia"` | Relancer `init-db.ps1`, ou définir `DB_USERNAME` et `DB_PASSWORD`. |
| `relation "..." does not exist` | Les scripts SQL n'ont pas été exécutés sur cette instance PostgreSQL. |
| `Port ... already in use` | `scripts\stop-all.ps1`, ou fermer le programme qui occupe le port. |
| Erreur de compilation sur `com.recoia.grpc...` | Lancer `mvn -f backend\pom.xml clean install -DskipTests` depuis la racine. |
| L'interface affiche « Serveur injoignable » | La passerelle (8080) n'est pas démarrée, ou Angular n'est pas servi sur le port 4200 (CORS). |
| `npm ci` échoue | Vérifier `node -v` ; sinon `npx -y npm@11 ci`. |

## 12. Publier sur GitHub

Créer un dépôt vide sur GitHub, puis depuis le dossier `RecoIA` :

```powershell
git init -b main
git add .
git commit -m "RecoIA : plateforme de recommandation de formations"
git remote add origin https://github.com/<votre-compte>/RecoIA.git
git push -u origin main
```

Le fichier `.github/workflows/build.yml` fait compiler et tester le projet par GitHub à chaque envoi
(onglet *Actions*).
