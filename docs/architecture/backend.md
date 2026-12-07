# Architecture backend

![Architecture backend](../diagrams/backend-architecture.png)

## Services

| Service | Type | Responsabilité |
|---|---|---|
| config-service | technique | Spring Cloud Config Server : sert les fichiers de `config-repo/` |
| discovery-service | technique | Eureka : annuaire des instances |
| api-gateway | technique | Spring Cloud Gateway : point d'entrée, CORS, vérification du JWT, contrôle des rôles |
| user-service | métier | comptes, mots de passe BCrypt, émission des JWT, profils |
| catalog-service | métier | formations, catégories, images, recherche, import CSV et JSON |
| interaction-service | métier | consultations, notes, favoris, feedbacks |
| recommendation-service | métier | moteur TF-IDF et similarité cosinus, historique des recommandations |
| analytics-service | métier | API GraphQL du tableau de bord, relevés statistiques |
| recoia-grpc-contracts | bibliothèque | fichiers `.proto`, classes générées, jeton interne, cycle de vie du serveur gRPC |

## Couches d'un microservice métier

`controller` (HTTP) → `service` (règles métier) → `repository` (Spring Data JPA) → base.
`dto` décrit ce qui entre et sort, `mapper` (MapStruct) convertit les entités, `config` regroupe
sécurité et gRPC, `exception` produit des erreurs JSON homogènes. Selon le service : `grpc` (serveur),
`client` (appels sortants), `engine` (moteur), `util` (lecture des imports).

## Trois styles de communication

| Style | Usage | Pourquoi |
|---|---|---|
| REST | navigateur vers passerelle vers services | simple, standard pour une interface web |
| gRPC | entre microservices | contrat typé et vérifié à la compilation, binaire, rapide |
| GraphQL | tableau de bord administrateur | une seule requête compose exactement les indicateurs affichés |

![Communications gRPC](../diagrams/communications-grpc.png)

## Parcours d'une recommandation

![Séquence de recommandation](../diagrams/sequence-recommandation.png)

## Données : une base par service

| Base | Tables |
|---|---|
| user_db | `users`, `user_skills`, `user_interests`, `user_preferred_categories` |
| catalog_db | `categories`, `formations`, `formation_keywords` |
| interaction_db | `consultations`, `ratings`, `favorites`, `feedbacks` |
| reco_db | `recommendations` |
| analytics_db | `stats_snapshots` |

Aucun service n'accède à la base d'un autre. Les références entre bases sont de simples identifiants
(`user_id`, `formation_id`) sans clé étrangère ; la cohérence est assurée par les appels gRPC.
Les scripts SQL sont la référence du schéma (`ddl-auto: none`).

## Sécurité

1. user-service vérifie le mot de passe (BCrypt) et signe un JWT HS256 (identifiant, email, rôle).
2. La passerelle vérifie la signature, l'expiration et le rôle avant de router.
3. Chaque microservice revérifie le jeton : appeler directement son port ne contourne rien.
4. L'identifiant de l'étudiant est lu dans le jeton, jamais dans l'URL : un étudiant ne peut pas
   lire les données d'un autre.
5. Les appels gRPC portent un jeton interne partagé.

Choix assumés pour un projet local : secret symétrique commun, gRPC sans TLS, pas de rafraîchissement
ni de révocation des jetons.
