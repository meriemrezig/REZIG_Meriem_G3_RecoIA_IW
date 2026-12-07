import { Component, input } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { LEVEL_OPTIONS, MODALITY_OPTIONS } from '../core/labels';
import { Category } from '../core/models';
import { ProfileForm } from './profile-form';
import { TagInput } from './tag-input';

@Component({
  selector: 'app-profile-fields',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, TagInput],
  template: `
    <div [formGroup]="form()">
      <fieldset>
        <legend>Identité et parcours</legend>
        <div class="form-grid">
          <mat-form-field appearance="outline">
            <mat-label>Prénom</mat-label>
            <input matInput formControlName="firstName" autocomplete="given-name">
            <mat-error>Le prénom est obligatoire (80 caractères au plus)</mat-error>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Nom</mat-label>
            <input matInput formControlName="lastName" autocomplete="family-name">
            <mat-error>Le nom est obligatoire (80 caractères au plus)</mat-error>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Niveau</mat-label>
            <mat-select formControlName="level">
              <mat-option [value]="null">Non précisé</mat-option>
              @for (option of levels; track option[0]) { <mat-option [value]="option[0]">{{ option[1] }}</mat-option> }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Filière</mat-label>
            <input matInput formControlName="fieldOfStudy" maxlength="160" placeholder="Master 2 Informatique">
          </mat-form-field>
          <mat-form-field appearance="outline" class="wide">
            <mat-label>Parcours académique</mat-label>
            <textarea matInput formControlName="academicBackground" maxlength="1000" rows="2"></textarea>
          </mat-form-field>
          <mat-form-field appearance="outline" class="wide">
            <mat-label>Objectif</mat-label>
            <input matInput formControlName="goal" maxlength="500" placeholder="Devenir data scientist">
          </mat-form-field>
        </div>
      </fieldset>

      <fieldset>
        <legend>Compétences et centres d'intérêt</legend>
        <p class="muted">Ce sont les informations les plus utiles à vos recommandations.</p>
        <app-tag-input label="Compétences" placeholder="Python, SQL, Java"
                       [tags]="form().controls.skills.value" (tagsChange)="set('skills', $event)" />
        <app-tag-input label="Centres d'intérêt" placeholder="Intelligence artificielle, cloud"
                       [tags]="form().controls.interests.value" (tagsChange)="set('interests', $event)" />
      </fieldset>

      <fieldset>
        <legend>Préférences</legend>
        <div class="form-grid">
          <mat-form-field appearance="outline" class="wide">
            <mat-label>Catégories préférées</mat-label>
            <mat-select formControlName="preferredCategories" multiple>
              @for (category of categories(); track category.id) {
                <mat-option [value]="category.name">{{ category.name }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Modalité souhaitée</mat-label>
            <mat-select formControlName="preferredModality">
              <mat-option [value]="null">Indifférente</mat-option>
              @for (option of modalities; track option[0]) { <mat-option [value]="option[0]">{{ option[1] }}</mat-option> }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Durée maximale (heures)</mat-label>
            <input matInput type="number" formControlName="maxDurationHours" min="1" max="2000">
            <mat-error>Entre 1 et 2000 heures</mat-error>
          </mat-form-field>
        </div>
      </fieldset>
    </div>
  `,
})
export class ProfileFields {
  readonly form = input.required<ProfileForm>();
  readonly categories = input<Category[]>([]);
  readonly levels = LEVEL_OPTIONS;
  readonly modalities = MODALITY_OPTIONS;

  set(name: 'skills' | 'interests', tags: string[]): void {
    const control = this.form().controls[name];
    control.setValue(tags);
    control.markAsDirty();
  }
}
