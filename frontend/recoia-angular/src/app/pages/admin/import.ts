import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { CatalogService } from '../../core/api/catalog.service';
import { errorMessage } from '../../core/errors';
import { ImportReport } from '../../core/models';

const HEADER = 'title;description;category;level;modality;durationHours;provider;language;keywords;imageUrl;videoUrl';
const EXAMPLE = 'Analyse de données avec Julia;Manipuler et visualiser des données avec Julia.;Data Science & IA;'
  + 'DEBUTANT;EN_LIGNE;18;Institut Atlas du Numérique;Français;Julia|data science;/images/categories/data.svg;';

@Component({
  selector: 'app-import-page',
  imports: [RouterLink, MatButtonModule, MatIconModule, MatProgressBarModule],
  template: `
    <div class="page narrow">
      <div class="page-head">
        <div>
          <h1>Importer des formations</h1>
          <p>Fichier CSV ou JSON encodé en UTF-8, 1000 formations au plus.</p>
        </div>
      </div>

      <section class="panel">
        <h2>Choisir un fichier</h2>
        <div class="actions">
          <input #picker type="file" accept=".csv,.json" hidden (change)="choose($event)">
          <button mat-stroked-button type="button" (click)="picker.click()"><mat-icon>attach_file</mat-icon> Parcourir</button>
          <span>{{ file()?.name ?? 'Aucun fichier choisi' }}</span>
        </div>
        @if (busy()) { <mat-progress-bar mode="indeterminate" aria-label="Import en cours" /> }
        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <button mat-flat-button type="button" class="send" [disabled]="!file() || busy()" (click)="send()">
          Importer les formations
        </button>
      </section>

      @if (report(); as r) {
        <section class="panel" role="status">
          <h2>Résultat</h2>
          <p><strong>{{ r.imported }}</strong> formation(s) importée(s) sur {{ r.total }}, {{ r.skipped }} ignorée(s).</p>
          @if (r.errors.length) {
            <ul class="errors">
              @for (message of r.errors; track $index) { <li>{{ message }}</li> }
            </ul>
          }
          <a mat-stroked-button routerLink="/admin/formations">Voir les formations</a>
        </section>
      }

      <section class="panel">
        <h2>Format attendu</h2>
        <p>Colonnes du CSV (séparateur « ; » ou « , »). Les mots-clés sont séparés par « | ».
          Une catégorie inconnue est créée automatiquement.</p>
        <pre>{{ header }}
{{ example }}</pre>
        <p>Niveau : DEBUTANT, INTERMEDIAIRE ou AVANCE. Modalité : EN_LIGNE, PRESENTIEL ou HYBRIDE.
          Le JSON est un tableau d'objets avec les mêmes noms de champs.</p>
        <button mat-button type="button" (click)="downloadTemplate()"><mat-icon>download</mat-icon> Télécharger le modèle CSV</button>
      </section>
    </div>
  `,
  styles: `
    .narrow { max-width: 860px; }
    .send { margin-top: 16px; }
    mat-progress-bar, .form-error { margin-top: 14px; }
    pre { overflow-x: auto; background: var(--paper); padding: 12px; border-radius: var(--radius-s); font-size: .82rem; }
    .errors { color: var(--rose); }
  `,
})
export class ImportPage {
  private readonly catalog = inject(CatalogService);

  readonly header = HEADER;
  readonly example = EXAMPLE;
  readonly file = signal<File | null>(null);
  readonly busy = signal(false);
  readonly report = signal<ImportReport | null>(null);
  readonly error = signal<string | null>(null);

  choose(event: Event): void {
    const field = event.target as HTMLInputElement;
    this.file.set(field.files?.[0] ?? null);
    field.value = '';
    this.report.set(null);
    this.error.set(null);
  }

  send(): void {
    const file = this.file();
    if (!file) {
      return;
    }
    this.busy.set(true);
    this.error.set(null);
    this.catalog.importFile(file).subscribe({
      next: (report) => {
        this.busy.set(false);
        this.report.set(report);
        this.file.set(null);
      },
      error: (error) => {
        this.busy.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }

  downloadTemplate(): void {
    // « ﻿ » : permet à Excel de reconnaître l'UTF-8
    const blob = new Blob([`﻿${HEADER}\r\n${EXAMPLE}\r\n`], { type: 'text/csv;charset=utf-8' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = 'modele-formations.csv';
    link.click();
    URL.revokeObjectURL(link.href);
  }
}
