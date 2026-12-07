import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatIconModule } from '@angular/material/icon';
import { AnalyticsService } from '../../core/api/analytics.service';
import { loader } from '../../core/loader';
import { Snapshot } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { BarChart } from '../../shared/bar-chart';
import { StateView } from '../../shared/state-view';
import { TrendChart } from '../../shared/trend-chart';

const INDICATORS: { key: Exclude<keyof Snapshot, 'capturedAt'>; label: string; color: string }[] = [
  { key: 'totalStudents', label: 'Étudiants', color: 'var(--blue)' },
  { key: 'totalConsultations', label: 'Consultations', color: 'var(--blue)' },
  { key: 'totalFavorites', label: 'Favoris', color: 'var(--rose)' },
  { key: 'totalRatings', label: 'Notes', color: '#8a5b00' },
  { key: 'acceptedRecommendations', label: 'Réponses « Me convient »', color: 'var(--teal)' },
  { key: 'rejectedRecommendations', label: 'Réponses « Ne me convient pas »', color: 'var(--rose)' },
];

@Component({
  selector: 'app-statistics-page',
  imports: [DatePipe, MatButtonModule, MatButtonToggleModule, MatIconModule, BarChart, StateView, TrendChart],
  template: `
    <div class="page">
      <div class="page-head">
        <div>
          <h1>Statistiques</h1>
          <p>Répartition par catégorie et évolution des relevés enregistrés.</p>
        </div>
        <div class="actions">
          <mat-button-toggle-group [value]="days()" (change)="setDays($event.value)" aria-label="Période affichée">
            <mat-button-toggle [value]="30">30 jours</mat-button-toggle>
            <mat-button-toggle [value]="90">90 jours</mat-button-toggle>
            <mat-button-toggle [value]="365">1 an</mat-button-toggle>
          </mat-button-toggle-group>
          <button mat-flat-button type="button" [disabled]="capturing()" (click)="capture()">
            <mat-icon>add_chart</mat-icon> Enregistrer un relevé
          </button>
        </div>
      </div>

      <app-state-view [loading]="stats.loading()" [error]="stats.error()" (retry)="stats.load()">
        @if (stats.data(); as data) {
          <div class="grid-two">
            <section class="panel">
              <h2>Formations par catégorie</h2>
              <app-bar-chart title="Formations par catégorie" unit="formations" [items]="formationBars()" />
            </section>
            <section class="panel">
              <h2>Consultations par catégorie</h2>
              <app-bar-chart title="Consultations par catégorie" unit="vues" color="var(--amber)" [items]="consultationBars()" />
            </section>
          </div>

          <section class="panel">
            <h2>Évolution</h2>
            <div class="trends">
              @for (trend of trends(); track trend.key) {
                <app-trend-chart [title]="trend.label" [color]="trend.color" [points]="trend.points" />
              }
            </div>
          </section>

          <section class="panel">
            <h2>Relevés enregistrés</h2>
            <div class="table-scroll">
              <table>
                <thead>
                  <tr><th>Date</th><th>Étudiants</th><th>Consultations</th><th>Favoris</th><th>Notes</th><th>Acceptées</th><th>Rejetées</th></tr>
                </thead>
                <tbody>
                  @for (row of data.statsHistory; track row.capturedAt) {
                    <tr>
                      <td>{{ row.capturedAt | date: 'd MMM y, HH:mm' }}</td>
                      <td>{{ row.totalStudents }}</td><td>{{ row.totalConsultations }}</td>
                      <td>{{ row.totalFavorites }}</td><td>{{ row.totalRatings }}</td>
                      <td>{{ row.acceptedRecommendations }}</td><td>{{ row.rejectedRecommendations }}</td>
                    </tr>
                  } @empty {
                    <tr><td colspan="7">Aucun relevé sur cette période.</td></tr>
                  }
                </tbody>
              </table>
            </div>
          </section>
        }
      </app-state-view>
    </div>
  `,
  styles: `
    .grid-two { margin-bottom: 20px; }
    .trends { display: grid; gap: 28px; grid-template-columns: repeat(auto-fit, minmax(min(360px, 100%), 1fr)); }
    table { width: 100%; border-collapse: collapse; font-size: .9rem; font-variant-numeric: tabular-nums; }
    th, td { text-align: left; padding: 9px 12px 9px 0; border-bottom: 1px solid var(--line); }
  `,
})
export class StatisticsPage {
  private readonly analytics = inject(AnalyticsService);
  private readonly notify = inject(NotifyService);

  readonly days = signal(90);
  readonly capturing = signal(false);
  readonly stats = loader(() => this.analytics.statistics(this.days()));

  readonly formationBars = computed(() =>
    (this.stats.data()?.categoryStats ?? []).map((c) => ({ label: c.category, value: c.formations })),
  );
  readonly consultationBars = computed(() =>
    [...(this.stats.data()?.categoryStats ?? [])]
      .sort((a, b) => b.consultations - a.consultations)
      .map((c) => ({ label: c.category, value: c.consultations })),
  );
  readonly trends = computed(() => {
    const history = [...(this.stats.data()?.statsHistory ?? [])].sort((a, b) => a.capturedAt.localeCompare(b.capturedAt));
    return INDICATORS.map((i) => ({ ...i, points: history.map((s) => ({ date: s.capturedAt, value: s[i.key] })) }));
  });

  constructor() {
    this.stats.load();
  }

  setDays(days: number): void {
    this.days.set(days);
    this.stats.load(true);
  }

  capture(): void {
    this.capturing.set(true);
    this.analytics.captureSnapshot().subscribe({
      next: () => {
        this.capturing.set(false);
        this.notify.success('Relevé enregistré');
        this.stats.load(true);
      },
      error: (error) => {
        this.capturing.set(false);
        this.notify.error(error);
      },
    });
  }
}
