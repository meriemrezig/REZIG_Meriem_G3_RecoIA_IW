import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { AuthService } from '../../core/auth/auth.service';
import { errorMessage } from '../../core/errors';

@Component({
  selector: 'app-login-page',
  imports: [ReactiveFormsModule, RouterLink, MatButtonModule, MatFormFieldModule, MatIconModule, MatInputModule],
  template: `
    <section class="auth">
      <h1>Se connecter</h1>
      @if (expire()) {
        <p class="notice" role="status">Votre session a expiré. Reconnectez-vous pour continuer.</p>
      }
      <form class="panel" [formGroup]="form" (ngSubmit)="submit()">
        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <mat-form-field appearance="outline">
          <mat-label>Adresse email</mat-label>
          <input matInput type="email" formControlName="email" autocomplete="username">
          <mat-error>Saisissez une adresse email valide</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Mot de passe</mat-label>
          <input matInput [type]="visible() ? 'text' : 'password'" formControlName="password" autocomplete="current-password">
          <button mat-icon-button matSuffix type="button" (click)="visible.set(!visible())"
                  [attr.aria-label]="visible() ? 'Masquer le mot de passe' : 'Afficher le mot de passe'">
            <mat-icon>{{ visible() ? 'visibility_off' : 'visibility' }}</mat-icon>
          </button>
          <mat-error>Saisissez votre mot de passe</mat-error>
        </mat-form-field>
        <button mat-flat-button class="submit" type="submit" [disabled]="busy()">
          {{ busy() ? 'Connexion…' : 'Se connecter' }}
        </button>
      </form>
      <p class="switch">Pas encore de compte ? <a routerLink="/inscription">Créer un compte étudiant</a></p>
    </section>
  `,
  styleUrl: './auth-pages.css',
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  // paramètres d'URL
  readonly expire = input<string>();
  readonly retour = input<string>();

  readonly busy = signal(false);
  readonly visible = signal(false);
  readonly error = signal<string | null>(null);
  readonly form = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { email, password } = this.form.getRawValue();
    this.busy.set(true);
    this.error.set(null);
    this.auth.login(email, password).subscribe({
      next: () => {
        const back = this.retour();
        // uniquement un chemin interne, jamais une adresse externe
        void this.router.navigateByUrl(back?.startsWith('/') && !back.startsWith('//') ? back : this.auth.homeUrl());
      },
      error: (error) => {
        this.busy.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }
}
