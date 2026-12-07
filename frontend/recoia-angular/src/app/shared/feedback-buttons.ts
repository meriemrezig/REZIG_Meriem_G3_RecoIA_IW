import { Component, computed, inject, input, output, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { InteractionService } from '../core/api/interaction.service';
import { NotifyService } from '../core/notify.service';

/** « Me convient » / « Ne me convient pas » : un second clic annule la réponse. */
@Component({
  selector: 'app-feedback-buttons',
  imports: [MatButtonModule, MatIconModule],
  template: `
    <button type="button" class="like" [class.selected]="value() === true" [attr.aria-pressed]="value() === true"
            mat-stroked-button [disabled]="busy()" (click)="answer(true)">
      <mat-icon>thumb_up</mat-icon> Me convient
    </button>
    <button type="button" class="dislike" [class.selected]="value() === false" [attr.aria-pressed]="value() === false"
            mat-stroked-button [disabled]="busy()" (click)="answer(false)">
      <mat-icon>thumb_down</mat-icon> Ne me convient pas
    </button>
  `,
  styles: `
    :host { display: flex; flex-wrap: wrap; gap: 8px; }
    .like.selected { background: var(--teal); color: #fff; }
    .dislike.selected { background: var(--rose); color: #fff; }
  `,
})
export class FeedbackButtons {
  private readonly interactions = inject(InteractionService);
  private readonly notify = inject(NotifyService);

  readonly formationId = input.required<number>();
  readonly changed = output<boolean | null>();
  readonly busy = signal(false);
  readonly value = computed(() => {
    this.interactions.mine(); // dépendance : recalcul quand l'état partagé change
    return this.interactions.feedbackOf(this.formationId());
  });

  answer(liked: boolean): void {
    const next = this.value() === liked ? null : liked;
    this.busy.set(true);
    this.interactions.setFeedback(this.formationId(), next).subscribe({
      next: () => {
        this.busy.set(false);
        this.notify.success(
          next === null ? 'Réponse retirée' : 'Merci, vos recommandations en tiennent compte');
        this.changed.emit(next);
      },
      error: (error) => {
        this.busy.set(false);
        this.notify.error(error);
      },
    });
  }
}
