# Architecture frontend

![Architecture frontend](../diagrams/frontend-architecture.png)

Angular 21, composants autonomes (*standalone*), signaux, Angular Material, RxJS.

## Organisation de `frontend/recoia-angular/src/app`

| Dossier | Contenu |
|---|---|
| `app.ts`, `app.routes.ts`, `app.config.ts` | coquille, routes protégées et chargées à la demande, fournisseurs |
| `layout/` | `header`, `sidebar` (menu différent selon le rôle) |
| `core/` | modèles TypeScript, session, gardes, intercepteur, services d'API, gestion des erreurs, `loader` |
| `shared/` | composants réutilisables |
| `pages/public` | accueil, connexion, inscription |
| `pages/student` | tableau de bord, catalogue, détail, recommandations, favoris, profil |
| `pages/admin` | tableau de bord, formations, formulaire, import, statistiques |

## Pages et adresses

| Adresse | Composant | Accès |
|---|---|---|
| `/` | `HomePage` | public |
| `/connexion`, `/inscription` | `LoginPage`, `RegisterPage` | visiteur |
| `/espace/tableau-de-bord` | `StudentDashboardPage` | étudiant |
| `/espace/catalogue`, `/espace/formations/:id` | `CatalogPage`, `FormationDetailPage` | étudiant |
| `/espace/recommandations`, `/espace/favoris`, `/espace/profil` | `RecommendationsPage`, `FavoritesPage`, `ProfilePage` | étudiant |
| `/admin/tableau-de-bord`, `/admin/statistiques` | `AdminDashboardPage`, `StatisticsPage` | admin |
| `/admin/formations`, `/admin/formations/nouvelle`, `/admin/formations/:id/modifier` | `AdminFormationsPage`, `FormationFormPage` | admin |
| `/admin/import` | `ImportPage` | admin |

## Trois mécanismes à connaître

- **État d'un chargement** (`core/loader.ts`) : chaque page décrit sa requête avec `loader(...)` ;
  il expose les signaux `data`, `loading`, `error`, affichés par `<app-state-view>`.
- **État partagé** (`core/api/interaction.service.ts`) : favoris, notes et feedbacks sont dans un signal ;
  un clic sur un cœur met à jour toutes les cartes.
- **Sécurité** : `roleGuard` protège l'affichage, `authInterceptor` ajoute le jeton et déconnecte sur 401.
  La protection réelle est côté serveur.

## Composant signature

`shared/affinity-gauge.ts` dessine le vecteur du profil et celui de la formation, séparés par l'angle
θ = arccos(similarité cosinus) calculé par le moteur.

## Graphiques

`bar-chart`, `donut-chart` et `trend-chart` sont écrits en SVG et CSS, sans bibliothèque externe.
