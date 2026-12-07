import { Routes } from '@angular/router';
import { guestGuard, roleGuard } from './core/auth/auth.guards';

/** Chaque page est chargée à la demande (lazy loading). */
export const routes: Routes = [
  { path: '', title: 'RecoIA', loadComponent: () => import('./pages/public/home').then((m) => m.HomePage) },
  {
    path: 'connexion', title: 'Connexion - RecoIA', canActivate: [guestGuard],
    loadComponent: () => import('./pages/public/login').then((m) => m.LoginPage),
  },
  {
    path: 'inscription', title: 'Inscription - RecoIA', canActivate: [guestGuard],
    loadComponent: () => import('./pages/public/register').then((m) => m.RegisterPage),
  },
  {
    path: 'espace', canActivate: [roleGuard('ETUDIANT')],
    children: [
      {
        path: 'tableau-de-bord', title: 'Tableau de bord - RecoIA',
        loadComponent: () => import('./pages/student/dashboard').then((m) => m.StudentDashboardPage),
      },
      {
        path: 'catalogue', title: 'Catalogue - RecoIA',
        loadComponent: () => import('./pages/student/catalog').then((m) => m.CatalogPage),
      },
      {
        path: 'formations/:id', title: 'Formation - RecoIA',
        loadComponent: () => import('./pages/student/formation-detail').then((m) => m.FormationDetailPage),
      },
      {
        path: 'recommandations', title: 'Mes recommandations - RecoIA',
        loadComponent: () => import('./pages/student/recommendations').then((m) => m.RecommendationsPage),
      },
      {
        path: 'favoris', title: 'Mes favoris - RecoIA',
        loadComponent: () => import('./pages/student/favorites').then((m) => m.FavoritesPage),
      },
      {
        path: 'profil', title: 'Mon profil - RecoIA',
        loadComponent: () => import('./pages/student/profile').then((m) => m.ProfilePage),
      },
      { path: '', pathMatch: 'full', redirectTo: 'tableau-de-bord' },
    ],
  },
  {
    path: 'admin', canActivate: [roleGuard('ADMIN')],
    children: [
      {
        path: 'tableau-de-bord', title: 'Administration - RecoIA',
        loadComponent: () => import('./pages/admin/dashboard').then((m) => m.AdminDashboardPage),
      },
      {
        path: 'formations', title: 'Gestion des formations - RecoIA',
        loadComponent: () => import('./pages/admin/formations').then((m) => m.AdminFormationsPage),
      },
      {
        path: 'formations/nouvelle', title: 'Nouvelle formation - RecoIA',
        loadComponent: () => import('./pages/admin/formation-form').then((m) => m.FormationFormPage),
      },
      {
        path: 'formations/:id/modifier', title: 'Modifier une formation - RecoIA',
        loadComponent: () => import('./pages/admin/formation-form').then((m) => m.FormationFormPage),
      },
      {
        path: 'import', title: 'Importer des formations - RecoIA',
        loadComponent: () => import('./pages/admin/import').then((m) => m.ImportPage),
      },
      {
        path: 'statistiques', title: 'Statistiques - RecoIA',
        loadComponent: () => import('./pages/admin/statistics').then((m) => m.StatisticsPage),
      },
      { path: '', pathMatch: 'full', redirectTo: 'tableau-de-bord' },
    ],
  },
  { path: '**', redirectTo: '' },
];
