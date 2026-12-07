import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth/auth.service';
import { Header } from './layout/header';
import { Sidebar } from './layout/sidebar';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Header, Sidebar],
  template: `
    <a class="visually-hidden" href="#contenu">Aller au contenu</a>
    <app-header />
    <div class="shell" [class.with-sidebar]="auth.isLoggedIn()">
      @if (auth.isLoggedIn()) {
        <app-sidebar />
      }
      <main id="contenu">
        <router-outlet />
      </main>
    </div>
  `,
  styles: `
    .shell.with-sidebar { display: grid; grid-template-columns: 256px minmax(0, 1fr); min-height: calc(100vh - 64px); }
    @media (max-width: 860px) { .shell.with-sidebar { grid-template-columns: minmax(0, 1fr); align-content: start; } }
  `,
})
export class App {
  protected readonly auth = inject(AuthService);
}
