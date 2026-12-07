import { Component, inject, signal, viewChild } from '@angular/core';
import { FormGroupDirective, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { tap } from 'rxjs';
import { CatalogService } from '../../core/api/catalog.service';
import { UserService } from '../../core/api/user.service';
import { errorMessage } from '../../core/errors';
import { loader } from '../../core/loader';
import { NotifyService } from '../../core/notify.service';
import { ProfileFields } from '../../shared/profile-fields';
import { createProfileForm, fillProfileForm } from '../../shared/profile-form';
import { StateView } from '../../shared/state-view';

@Component({
  selector: 'app-profile-page',
  imports: [ReactiveFormsModule, MatButtonModule, MatFormFieldModule, MatInputModule, ProfileFields, StateView],
  template: `
    <div class="page narrow">
      <div class="page-head">
        <div>
          <h1>Mon profil</h1>
          @if (user.data(); as u) { <p>{{ u.email }}</p> }
        </div>
      </div>

      <app-state-view [loading]="user.loading()" [error]="user.error()" (retry)="user.load()">
        <form class="panel" [formGroup]="form" (ngSubmit)="save()">
          <app-profile-fields [form]="form" [categories]="categories.data() ?? []" />
          @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
          <button mat-flat-button type="submit" [disabled]="saving()">Enregistrer le profil</button>
        </form>

        <form class="panel" [formGroup]="password" #passwordDirective="ngForm" (ngSubmit)="changePassword()">
          <h2>Changer de mot de passe</h2>
          <div class="form-grid">
            <mat-form-field appearance="outline">
              <mat-label>Mot de passe actuel</mat-label>
              <input matInput type="password" formControlName="current" autocomplete="current-password">
              <mat-error>Saisissez votre mot de passe actuel</mat-error>
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Nouveau mot de passe</mat-label>
              <input matInput type="password" formControlName="next" autocomplete="new-password">
              <mat-error>8 à 72 caractères, avec une lettre et un chiffre</mat-error>
            </mat-form-field>
          </div>
          @if (passwordError()) { <p class="form-error" role="alert">{{ passwordError() }}</p> }
          <button mat-stroked-button type="submit">Changer le mot de passe</button>
        </form>
      </app-state-view>
    </div>
  `,
  styles: `.narrow { max-width: 820px; }`,
})
export class ProfilePage {
  private readonly users = inject(UserService);
  private readonly catalog = inject(CatalogService);
  private readonly notify = inject(NotifyService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly form = createProfileForm(this.fb);
  readonly password = this.fb.group({
    current: ['', Validators.required],
    next: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72),
      Validators.pattern(/^(?=.*\p{L})(?=.*\d).*$/u)]],
  });
  private readonly passwordForm = viewChild<FormGroupDirective>('passwordDirective');

  readonly user = loader(() => this.users.me().pipe(tap((u) => fillProfileForm(this.form, u))));
  readonly categories = loader(() => this.catalog.categories());
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly passwordError = signal<string | null>(null);

  constructor() {
    this.user.load();
    this.categories.load();
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('Corrigez les champs signalés en rouge.');
      return;
    }
    this.saving.set(true);
    this.error.set(null);
    this.users.update(this.form.getRawValue()).subscribe({
      next: (updated) => {
        this.saving.set(false);
        fillProfileForm(this.form, updated);
        this.user.data.set(updated);
        this.notify.success('Profil enregistré. Vos recommandations en tiennent compte.');
      },
      error: (error) => {
        this.saving.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }

  changePassword(): void {
    if (this.password.invalid) {
      this.password.markAllAsTouched();
      return;
    }
    const { current, next } = this.password.getRawValue();
    this.passwordError.set(null);
    this.users.changePassword(current, next).subscribe({
      next: () => {
        // resetForm efface aussi l'état « formulaire envoyé » qui afficherait les champs en erreur
        this.passwordForm()?.resetForm();
        this.notify.success('Mot de passe modifié');
      },
      error: (error) => this.passwordError.set(errorMessage(error)),
    });
  }
}
