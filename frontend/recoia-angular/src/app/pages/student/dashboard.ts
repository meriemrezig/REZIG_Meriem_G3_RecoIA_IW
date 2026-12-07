import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { forkJoin, map, switchMap } from 'rxjs';
import { CatalogService } from '../../core/api/catalog.service';
import { InteractionService } from '../../core/api/interaction.service';
import { RecommendationService } from '../../core/api/recommendation.service';
import { UserService } from '../../core/api/user.service';
import { loader } from '../../core/loader';
import { User } from '../../core/models';
import { EmptyState } from '../../shared/empty-state';
import { FormationCard } from '../../shared/formation-card';
import { RecommendationCard } from '../../shared/recommendation-card';
import { StatTile } from '../../shared/stat-tile';
import { StateView } from '../../shared/state-view';

@Component({
  selector: 'app-student-dashboard-page',
  imports: [DatePipe, RouterLink, MatButtonModule, MatProgressBarModule, EmptyState, FormationCard,
    RecommendationCard, StatTile, StateView],
  templateUrl: './dashboard.html',
  styles: `
    .tiles { display: grid; gap: 16px; grid-template-columns: repeat(auto-fit, minmax(190px, 1fr)); margin-bottom: 28px; }
    .completeness { margin-bottom: 28px; }
    mat-progress-bar { margin: 8px 0 12px; }
    section { margin-top: 32px; }
    .viewed-at { font-size: .82rem; margin: 6px 2px 0; }
    .recent { display: flex; flex-direction: column; }
    .recent app-formation-card { flex: 1; }
  `,
})
export class StudentDashboardPage {
  private readonly catalog = inject(CatalogService);
  private readonly interactions = inject(InteractionService);
  private readonly recommendationService = inject(RecommendationService);
  private readonly users = inject(UserService);

  readonly profile = loader(() => this.users.me());
  readonly recommendations = loader(() => this.recommendationService.mine(3));
  /** Interactions de l'étudiant, complétées par le détail des formations consultées récemment. */
  readonly activity = loader(() =>
    this.interactions.load().pipe(
      switchMap((mine) => {
        const ids = [...new Set(mine.recentConsultations.map((c) => c.formationId))].slice(0, 4);
        return forkJoin({ formations: this.catalog.byIds(ids) }).pipe(
          map(({ formations }) =>
            ids.flatMap((id) => {
              const formation = formations.find((f) => f.id === id);
              const viewedAt = mine.recentConsultations.find((c) => c.formationId === id)!.viewedAt;
              return formation ? [{ formation, viewedAt }] : [];
            }),
          ),
        );
      }),
    ),
  );

  readonly counters = computed(() => {
    const mine = this.interactions.mine();
    return [
      { icon: 'favorite', label: 'Favoris', value: mine.favoriteIds.length },
      { icon: 'star', label: 'Formations notées', value: mine.ratings.length },
      { icon: 'thumb_up', label: '« Me convient »', value: mine.feedbacks.filter((f) => f.liked).length },
      { icon: 'thumb_down', label: '« Ne me convient pas »', value: mine.feedbacks.filter((f) => !f.liked).length },
    ];
  });

  constructor() {
    this.profile.load();
    this.activity.load();
    this.recommendations.load();
  }

  completeness(user: User) {
    const checks: [string, boolean][] = [
      ['niveau', !!user.level],
      ['compétences', user.skills.length > 0],
      ["centres d'intérêt", user.interests.length > 0],
      ['objectif', !!user.goal],
      ['catégories préférées', user.preferredCategories.length > 0],
    ];
    const missing = checks.filter(([, done]) => !done).map(([label]) => label);
    return { percent: Math.round(((checks.length - missing.length) / checks.length) * 100), missing };
  }

  refreshRecommendations(): void {
    this.recommendations.load(true);
  }
}
