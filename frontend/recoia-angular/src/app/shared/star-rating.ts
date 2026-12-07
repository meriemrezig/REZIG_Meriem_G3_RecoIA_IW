import { Component, input, output, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

/** Cinq étoiles, utilisables à la souris comme au clavier. */
@Component({
  selector: 'app-star-rating',
  imports: [MatIconModule],
  template: `
    @for (star of stars; track star) {
      <button type="button" [disabled]="disabled()" [attr.aria-label]="'Noter ' + star + ' sur 5'"
              [attr.aria-pressed]="value() === star" (click)="rated.emit(star)"
              (mouseenter)="hover.set(star)" (mouseleave)="hover.set(0)">
        <mat-icon>{{ star <= (hover() || value()) ? 'star' : 'star_border' }}</mat-icon>
      </button>
    }
  `,
  styles: `
    :host { display: inline-flex; }
    button { background: none; border: 0; padding: 2px; cursor: pointer; color: var(--amber); }
    button:disabled { cursor: default; }
    mat-icon { font-size: 30px; width: 30px; height: 30px; }
  `,
})
export class StarRating {
  readonly value = input(0);
  readonly disabled = input(false);
  readonly rated = output<number>();
  readonly stars = [1, 2, 3, 4, 5];
  readonly hover = signal(0);
}
