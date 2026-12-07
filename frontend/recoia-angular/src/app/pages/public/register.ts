import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { CatalogService } from '../../core/api/catalog.service';
import { AuthService } from '../../core/auth/auth.service';
import { errorMessage } from '../../core/errors';
import { NotifyService } from '../../core/notify.service';
import { loader } from '../../core/loader';
import { ProfileFields } from '../../shared/profile-fields';
import { createProfileForm } from '../../shared/profile-form';

@Component({
  selector: 'app-register-page',
  imports: [ReactiveFormsModule, RouterLink, MatButtonModule, MatFormFieldModule, MatInputModule, ProfileFields],
  template: `
    <section class="auth large">
      <h1>Créer un compte étudiant</h1>
      <p class="muted">Seuls l'email, le mot de passe, le prénom et le nom sont obligatoires.</p>
      <form class="panel" [formGroup]="account" (ngSubmit)="submit()">
        <fieldset>
          <legend>Votre compte</legend>
          <div class="form-grid">
            <mat-form-field appearance="outline" class="wide">
              <mat-label>Adresse email</mat-label>
              <input matInput type="email" formControlName="email" autocomplete="email">
              <mat-error>Saisissez une adresse email valide</mat-error>
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Mot de passe</mat-label>
              <input matInput type="password" formControlName="password" autocomplete="new-password">
              <mat-hint>8 caractères au moins, avec une lettre et un chiffre</mat-hint>
              <mat-error>8 à 72 caractères, avec une lettre et un chiffre</mat-error>
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Confirmer le mot de passe</mat-label>
              <input matInput type="password" formControlName="confirmation" autocomplete="new-password">
              <mat-error>Répétez le mot de passe</mat-error>
            </mat-form-field>
          </div>
        </fieldset>

        <app-profile-fields [form]="profile" [categories]="highlights.data()?.categories ?? []" />
        @if (highlights.error()) {
          <p class="muted">La liste des catégories est indisponible ; vous pourrez la compléter dans votre profil.</p>
        }

        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <button mat-flat-button class="submit" type="submit" [disabled]="busy()">
          {{ busy() ? 'Création…' : 'Créer mon compte' }}
        </button>
      </form>
      <p class="switch">Déjà inscrit ? <a routerLink="/connexion">Se connecter</a></p>
    </section>
  `,
  styleUrl: './auth-pages.css',
})
export class RegisterPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly notify = inject(NotifyService);
  private readonly catalog = inject(CatalogService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly highlights = loader(() => this.catalog.highlights());
  readonly busy = signal(false);
  readonly error = signal<string | null>(null);

  readonly account = this.fb.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(160)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72),
      Validators.pattern(/^(?=.*\p{L})(?=.*\d).*$/u)]],
    confirmation: ['', Validators.required],
  });
  readonly profile = createProfileForm(this.fb);

  constructor() {
    this.highlights.load();
  }

  submit(): void {
    const { email, password, confirmation } = this.account.getRawValue();
    if (this.account.invalid || this.profile.invalid) {
      this.account.markAllAsTouched();
      this.profile.markAllAsTouched();
      this.error.set('Corrigez les champs signalés en rouge.');
      return;
    }
    if (password !== confirmation) {
      this.error.set('Les deux mots de passe sont différents.');
      return;
    }
    this.busy.set(true);
    this.error.set(null);
    this.auth.register({ email, password, ...this.profile.getRawValue() }).subscribe({
      next: () => {
        this.notify.success('Compte créé, bienvenue sur RecoIA');
        void this.router.navigateByUrl(this.auth.homeUrl());
      },
      error: (error) => {
        this.busy.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }
}
