# État des vérifications

L'environnement dans lequel le projet a été écrit n'avait pas accès au dépôt Maven Central.
**Le code Spring Boot n'a donc été ni compilé ni exécuté.** Ce document distingue ce qui a été
contrôlé de ce qui reste à contrôler sur votre machine.

## Contrôlé

| Élément | Comment |
|---|---|
| Application Angular | compilation de production (`npm run build`) sans erreur |
| Installation des dépendances Angular | `npm ci` avec npm 10 |
| Interface | 23 scénarios joués dans Chromium (inscription, connexion, gardes, catalogue, notes, favoris, feedbacks, profil, gestion et import des formations, statistiques, affichage mobile) contre une **API simulée temporaire**, et non contre le backend |
| Scripts SQL et données de démonstration | chargés dans un vrai PostgreSQL 16 |
| Moteur de recommandation | 23 tests JUnit exécutés hors Spring, résultats examinés sur les données de démonstration |
| Lecture des imports CSV | 9 tests JUnit exécutés hors Spring |
| Contrats gRPC et jeton interne | `.proto` compilés avec `protoc` ; appel gRPC réel (accepté avec le bon jeton, refusé sinon), avec une version de gRPC différente de celle du projet |
| Entités JPA et tables SQL | noms des colonnes comparés par relecture |
| Comptes de démonstration | mots de passe vérifiés contre les empreintes BCrypt |

## Non contrôlé

- Compilation Maven complète avec Spring Boot 4.0 et Spring Cloud 2025.1.
- Tests d'intégration Spring (`mvn verify`).
- Démarrage des services, Config Server, Eureka, passerelle.
- Scénarios de bout en bout contre le vrai backend (`tests/smoke_test.py`).
- Scripts PowerShell, `docker-compose.yml`, workflow GitHub Actions.

## Première exécution conseillée

1. `mvn -f backend\pom.xml clean install -DskipTests` : corriger les éventuelles erreurs de compilation.
2. `mvn -f backend\pom.xml clean verify` : lancer les tests.
3. Démarrer les services puis `python tests\smoke_test.py`.
