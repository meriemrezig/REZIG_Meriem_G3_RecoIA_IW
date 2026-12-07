import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { AuthService } from '../core/auth/auth.service';

@Component({
  selector: 'app-header',
  imports: [RouterLink, MatButtonModule, MatIconModule, MatMenuModule],
  template: `
    <a class="brand" [routerLink]="auth.isLoggedIn() ? auth.homeUrl() : '/'">
      <img src="logo.svg" alt="" width="34" height="34"> RecoIA
    </a>
    <nav aria-label="Compte">
      @if (auth.user(); as user) {
        <button mat-button type="button" [matMenuTriggerFor]="menu">
          <mat-icon>account_circle</mat-icon> {{ user.firstName }} {{ user.lastName }}
        </button>
        <mat-menu #menu="matMenu">
          <span mat-menu-item disabled>{{ user.role === 'ADMIN' ? 'Administration' : user.email }}</span>
          @if (user.role === 'ETUDIANT') {
            <a mat-menu-item routerLink="/espace/profil"><mat-icon>badge</mat-icon> Mon profil</a>
          }
          <button mat-menu-item type="button" (click)="auth.logout()"><mat-icon>logout</mat-icon> Se déconnecter</button>
        </mat-menu>
      } @else {
        <a mat-button routerLink="/connexion">Se connecter</a>
        <a mat-flat-button routerLink="/inscription">Créer un compte</a>
      }
    </nav>
  `,
  styles: `
    :host { display: flex; align-items: center; justify-content: space-between; gap: 12px; height: 64px; padding: 0 20px; background: var(--card); border-bottom: 1px solid var(--line); position: sticky; top: 0; z-index: 10; }
    .brand { display: flex; align-items: center; gap: 10px; font-family: var(--display); font-weight: 800; font-size: 1.35rem; color: var(--ink); text-decoration: none; }
    nav { display: flex; gap: 8px; }
  `,
})
export class Header {
  protected readonly auth = inject(AuthService);
}
