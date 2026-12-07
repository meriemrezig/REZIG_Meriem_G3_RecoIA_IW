import { Component, computed, inject, input, output, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { InteractionService } from '../core/api/interaction.service';
import { NotifyService } from '../core/notify.service';

@Component({
  selector: 'app-favorite-button',
  imports: [MatButtonModule, MatIconModule, MatTooltipModule],
  template: `
    <button mat-icon-button type="button" [disabled]="busy()" [attr.aria-pressed]="active()"
            [attr.aria-label]="label()" [matTooltip]="label()" (click)="toggle($event)">
      <mat-icon [class.active]="active()">{{ active() ? 'favorite' : 'favorite_border' }}</mat-icon>
    </button>
  `,
  styles: `.active { color: var(--rose); }`,
})
export class FavoriteButton {
  private readonly interactions = inject(InteractionService);
  private readonly notify = inject(NotifyService);

  readonly formationId = input.required<number>();
  readonly changed = output<boolean>();
  readonly busy = signal(false);
  readonly active = computed(() => this.interactions.favoriteIds().has(this.formationId()));
  readonly label = computed(() => (this.active() ? 'Retirer des favoris' : 'Ajouter aux favoris'));

  toggle(event: Event): void {
    event.stopPropagation();
    const favorite = !this.active();
    this.busy.set(true);
    this.interactions.setFavorite(this.formationId(), favorite).subscribe({
      next: () => {
        this.busy.set(false);
        this.notify.success(favorite ? 'Ajoutée à vos favoris' : 'Retirée de vos favoris');
        this.changed.emit(favorite);
      },
      error: (error) => {
        this.busy.set(false);
        this.notify.error(error);
      },
    });
  }
}
