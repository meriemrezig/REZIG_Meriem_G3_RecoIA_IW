import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

/** Affiche l'attente ou l'erreur ; sinon le contenu placé à l'intérieur de la balise. */
@Component({
  selector: 'app-state-view',
  imports: [MatButtonModule, MatIconModule, MatProgressSpinnerModule],
  template: `
    @if (error()) {
      <div class="state" role="alert">
        <mat-icon aria-hidden="true">cloud_off</mat-icon>
        <p>{{ error() }}</p>
        <button mat-flat-button type="button" (click)="retry.emit()">Réessayer</button>
      </div>
    } @else if (loading()) {
      <div class="state" role="status">
        <mat-spinner diameter="40" />
        <span class="visually-hidden">Chargement en cours</span>
      </div>
    } @else {
      <ng-content />
    }
  `,
  styles: `
    :host { display: block; }
    .state { display: grid; justify-items: center; gap: 10px; padding: 48px 16px; text-align: center; color: var(--ink-soft); }
    mat-icon { font-size: 40px; width: 40px; height: 40px; color: var(--rose); }
  `,
})
export class StateView {
  readonly loading = input(false);
  readonly error = input<string | null>(null);
  readonly retry = output<void>();
}
