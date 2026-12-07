import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../core/auth/auth.service';

const STUDENT_LINKS = [
  { path: '/espace/tableau-de-bord', icon: 'dashboard', label: 'Tableau de bord' },
  { path: '/espace/recommandations', icon: 'auto_awesome', label: 'Mes recommandations' },
  { path: '/espace/catalogue', icon: 'menu_book', label: 'Catalogue' },
  { path: '/espace/favoris', icon: 'favorite', label: 'Mes favoris' },
  { path: '/espace/profil', icon: 'person', label: 'Mon profil' },
];

const ADMIN_LINKS = [
  { path: '/admin/tableau-de-bord', icon: 'dashboard', label: 'Tableau de bord' },
  { path: '/admin/formations', icon: 'school', label: 'Formations' },
  { path: '/admin/import', icon: 'upload_file', label: 'Importer' },
  { path: '/admin/statistiques', icon: 'insights', label: 'Statistiques' },
];

/** Le menu dépend du rôle de l'utilisateur connecté. */
@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive, MatIconModule],
  template: `
    <nav aria-label="Navigation principale">
      @for (link of links(); track link.path) {
        <a [routerLink]="link.path" routerLinkActive="active" ariaCurrentWhenActive="page">
          <mat-icon aria-hidden="true">{{ link.icon }}</mat-icon> <span>{{ link.label }}</span>
        </a>
      }
    </nav>
  `,
  styles: `
    :host { display: block; background: var(--ink); padding: 18px 12px; }
    nav { display: grid; gap: 4px; position: sticky; top: 82px; }
    a { display: flex; align-items: center; gap: 12px; padding: 10px 12px; border-radius: var(--radius-s); color: #cdd1f5; text-decoration: none; font-weight: 500; }
    a:hover { background: rgba(255, 255, 255, .08); }
    a.active { background: #fff; color: var(--ink); }
    @media (max-width: 860px) {
      :host { padding: 8px; overflow-x: auto; }
      nav { display: flex; position: static; }
      a { white-space: nowrap; gap: 6px; font-size: .9rem; }
    }
  `,
})
export class Sidebar {
  private readonly auth = inject(AuthService);
  readonly links = computed(() => (this.auth.role() === 'ADMIN' ? ADMIN_LINKS : STUDENT_LINKS));
}
