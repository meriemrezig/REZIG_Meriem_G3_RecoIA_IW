import { Component, inject, input, output } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { debounceTime, distinctUntilChanged, map } from 'rxjs';
import { LEVEL_OPTIONS, MODALITY_OPTIONS } from '../core/labels';
import { Category, FormationFilter, Level, Modality } from '../core/models';

export type FilterValues = Omit<FormationFilter, 'page' | 'size'>;

/** Barre de recherche et filtres du catalogue. Émet les valeurs après une courte pause de saisie. */
@Component({
  selector: 'app-formation-filters',
  imports: [ReactiveFormsModule, MatButtonModule, MatFormFieldModule, MatIconModule, MatInputModule, MatSelectModule],
  template: `
    <form [formGroup]="form" role="search" (submit)="$event.preventDefault()">
      <mat-form-field appearance="outline" class="search" subscriptSizing="dynamic">
        <mat-label>Rechercher un titre, un sujet, un mot-clé</mat-label>
        <mat-icon matPrefix>search</mat-icon>
        <input matInput type="search" formControlName="search">
      </mat-form-field>
      <mat-form-field appearance="outline" subscriptSizing="dynamic">
        <mat-label>Catégorie</mat-label>
        <mat-select formControlName="categoryId">
          <mat-option [value]="null">Toutes</mat-option>
          @for (category of categories(); track category.id) { <mat-option [value]="category.id">{{ category.name }}</mat-option> }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline" subscriptSizing="dynamic">
        <mat-label>Niveau</mat-label>
        <mat-select formControlName="level">
          <mat-option [value]="null">Tous</mat-option>
          @for (option of levels; track option[0]) { <mat-option [value]="option[0]">{{ option[1] }}</mat-option> }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline" subscriptSizing="dynamic">
        <mat-label>Modalité</mat-label>
        <mat-select formControlName="modality">
          <mat-option [value]="null">Toutes</mat-option>
          @for (option of modalities; track option[0]) { <mat-option [value]="option[0]">{{ option[1] }}</mat-option> }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline" subscriptSizing="dynamic">
        <mat-label>Durée maximale</mat-label>
        <mat-select formControlName="maxDuration">
          <mat-option [value]="null">Sans limite</mat-option>
          @for (hours of durations; track hours) { <mat-option [value]="hours">{{ hours }} heures</mat-option> }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline" subscriptSizing="dynamic">
        <mat-label>Trier par</mat-label>
        <mat-select formControlName="sort">
          <mat-option value="recent">Les plus récentes</mat-option>
          <mat-option value="title">Titre</mat-option>
          <mat-option value="duration">Durée</mat-option>
        </mat-select>
      </mat-form-field>
      <button mat-button type="button" (click)="form.reset()"><mat-icon>restart_alt</mat-icon> Réinitialiser</button>
    </form>
  `,
  styles: `
    :host { display: block; margin-bottom: 24px; }
    form { display: grid; gap: 12px; grid-template-columns: repeat(auto-fill, minmax(170px, 1fr)); align-items: center; }
    .search { grid-column: 1 / -1; }
    button { justify-self: start; }
  `,
})
export class FormationFilters {
  private readonly fb = inject(NonNullableFormBuilder);

  readonly categories = input<Category[]>([]);
  readonly filtersChange = output<FilterValues>();
  readonly levels = LEVEL_OPTIONS;
  readonly modalities = MODALITY_OPTIONS;
  readonly durations = [15, 20, 30, 40, 60];

  readonly form = this.fb.group({
    search: '',
    categoryId: this.fb.control<number | null>(null),
    level: this.fb.control<Level | null>(null),
    modality: this.fb.control<Modality | null>(null),
    maxDuration: this.fb.control<number | null>(null),
    sort: this.fb.control<FilterValues['sort']>('recent'),
  });

  constructor() {
    this.form.valueChanges
      .pipe(
        debounceTime(300),
        map(() => this.form.getRawValue()),
        distinctUntilChanged((a, b) => JSON.stringify(a) === JSON.stringify(b)),
        takeUntilDestroyed(),
      )
      .subscribe((values) => this.filtersChange.emit(values));
  }
}
