import { DecimalPipe } from '@angular/common';
import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { switchMap } from 'rxjs';
import { CatalogService } from '../../core/api/catalog.service';
import { InteractionService } from '../../core/api/interaction.service';
import { RecommendationService } from '../../core/api/recommendation.service';
import { LEVELS, MODALITIES } from '../../core/labels';
import { loader } from '../../core/loader';
import { NotifyService } from '../../core/notify.service';
import { FavoriteButton } from '../../shared/favorite-button';
import { FeedbackButtons } from '../../shared/feedback-buttons';
import { MediaPipe } from '../../shared/media.pipe';
import { StarRating } from '../../shared/star-rating';
import { StateView } from '../../shared/state-view';

@Component({
  selector: 'app-formation-detail-page',
  imports: [DecimalPipe, RouterLink, MatButtonModule, MatFormFieldModule, MatIconModule, MatInputModule, FavoriteButton,
    FeedbackButtons, MediaPipe, StarRating, StateView],
  templateUrl: './formation-detail.html',
  styleUrl: './formation-detail.css',
})
export class FormationDetailPage {
  private readonly catalog = inject(CatalogService);
  private readonly interactions = inject(InteractionService);
  private readonly recommendations = inject(RecommendationService);
  private readonly notify = inject(NotifyService);

  /** Paramètre « :id » de l'URL. */
  readonly id = input.required<string>();
  private readonly formationId = computed(() => Number(this.id()));

  readonly levels = LEVELS;
  readonly modalities = MODALITIES;
  readonly formation = loader(() => this.catalog.get(this.formationId()));
  readonly summary = loader(() => this.interactions.summary(this.formationId()));
  readonly similar = loader(() => this.recommendations.similar(this.formationId()));

  readonly score = signal(0);
  readonly comment = signal('');
  readonly saving = signal(false);
  readonly myRating = computed(() => {
    this.interactions.mine();
    return this.interactions.ratingOf(this.formationId());
  });

  constructor() {
    // relancé quand on passe d'une formation à une formation similaire
    effect(() => {
      const id = this.formationId();
      untracked(() => this.open(id));
    });
  }

  private open(id: number): void {
    this.score.set(0);
    this.comment.set('');
    for (const part of [this.formation, this.summary, this.similar]) {
      part.data.set(null);
      part.load();
    }
    // la consultation est enregistrée puis l'état personnel est relu
    this.interactions
      .recordView(id)
      .pipe(switchMap(() => this.interactions.load()))
      .subscribe({
        next: () => {
          if (id === this.formationId()) {
            this.score.set(this.myRating()?.score ?? 0);
            this.comment.set(this.myRating()?.comment ?? '');
          }
        },
        error: (error) => this.notify.error(error),
      });
  }

  saveRating(): void {
    this.saving.set(true);
    this.interactions.rate(this.formationId(), this.score(), this.comment().trim() || null).subscribe({
      next: () => this.afterRating('Note enregistrée'),
      error: (error) => this.fail(error),
    });
  }

  removeRating(): void {
    this.saving.set(true);
    this.interactions.removeRating(this.formationId()).subscribe({
      next: () => {
        this.score.set(0);
        this.comment.set('');
        this.afterRating('Note supprimée');
      },
      error: (error) => this.fail(error),
    });
  }

  private afterRating(message: string): void {
    this.saving.set(false);
    this.notify.success(message);
    this.summary.load(true);
  }

  private fail(error: unknown): void {
    this.saving.set(false);
    this.notify.error(error);
  }
}
