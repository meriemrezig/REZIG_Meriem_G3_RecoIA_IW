import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { AnalyticsService } from '../../core/api/analytics.service';
import { RecommendationService } from '../../core/api/recommendation.service';
import { loader } from '../../core/loader';
import { FormationStat, PlatformStats } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { BarChart, BarItem } from '../../shared/bar-chart';
import { DonutChart, Segment } from '../../shared/donut-chart';
import { StatTile } from '../../shared/stat-tile';
import { StateView } from '../../shared/state-view';

/** Tableau de bord administrateur : toutes les valeurs viennent de l'API GraphQL. */
@Component({
  selector: 'app-admin-dashboard-page',
  imports: [DecimalPipe, RouterLink, MatButtonModule, MatIconModule, BarChart, DonutChart, StatTile, StateView],
  templateUrl: './dashboard.html',
  styles: `
    .tiles { display: grid; gap: 16px; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); margin-bottom: 20px; }
    .grid-two { margin-top: 20px; }
  `,
})
export class AdminDashboardPage {
  private readonly analytics = inject(AnalyticsService);
  private readonly recommendations = inject(RecommendationService);
  private readonly notify = inject(NotifyService);

  readonly stats = loader(() => this.analytics.dashboard());
  readonly refreshing = signal(false);

  constructor() {
    this.stats.load();
  }

  refreshRecommendations(): void {
    this.refreshing.set(true);
    this.recommendations.refreshAll().subscribe({
      next: (report) => {
        this.refreshing.set(false);
        const failures = report.failures ? `, ${report.failures} échec(s)` : '';
        this.notify.success(`${report.recommendations} recommandations calculées pour ${report.students} étudiants${failures}`);
        this.stats.load(true);
      },
      error: (error) => {
        this.refreshing.set(false);
        this.notify.error(error);
      },
    });
  }

  bars(stats: FormationStat[]): BarItem[] {
    return stats.map((s) => ({ label: s.title, value: s.count }));
  }

  segments(stats: PlatformStats): Segment[] {
    return [
      { label: 'Acceptées', value: stats.acceptedRecommendations, color: 'var(--teal)' },
      { label: 'Rejetées', value: stats.rejectedRecommendations, color: 'var(--rose)' },
    ];
  }
}
