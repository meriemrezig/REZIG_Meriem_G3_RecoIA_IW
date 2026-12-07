import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatIconModule } from '@angular/material/icon';
import { InteractionService } from '../../core/api/interaction.service';
import { RecommendationService } from '../../core/api/recommendation.service';
import { loader } from '../../core/loader';
import { NotifyService } from '../../core/notify.service';
import { EmptyState } from '../../shared/empty-state';
import { RecommendationCard } from '../../shared/recommendation-card';
import { StateView } from '../../shared/state-view';

@Component({
  selector: 'app-recommendations-page',
  imports: [DatePipe, RouterLink, MatButtonModule, MatExpansionModule, MatIconModule, EmptyState,
    RecommendationCard, StateView],
  template: `
    <div class="page">
      <div class="page-head">
        <div>
          <h1>Mes recommandations</h1>
          @if (list.data(); as data) {
            <p>Calculées le {{ data.generatedAt | date: 'd MMMM à HH:mm' }}. Chaque réponse relance le calcul.</p>
          }
        </div>
        <button mat-stroked-button type="button" (click)="list.load()"><mat-icon>refresh</mat-icon> Actualiser</button>
      </div>

      <app-state-view [loading]="list.loading()" [error]="list.error()" (retry)="list.load()">
        @if (list.data(); as data) {
          @if (!data.profileComplete) {
            <div class="panel notice">
              <p>Votre profil ne contient ni compétence ni centre d'intérêt : le classement reste général.</p>
              <a mat-flat-button routerLink="/espace/profil">Compléter mon profil</a>
            </div>
          }
          <div class="stack">
            @for (item of data.items; track item.formation.id) {
              <app-recommendation-card [recommendation]="item" (changed)="refresh()" />
            } @empty {
              <app-empty-state icon="auto_awesome" title="Aucune recommandation">
                Complétez votre profil ou ajoutez des favoris.
              </app-empty-state>
            }
          </div>
        }
      </app-state-view>

      <mat-expansion-panel class="history" (opened)="history.load(true)">
        <mat-expansion-panel-header>
          <mat-panel-title>Historique des formations recommandées</mat-panel-title>
        </mat-expansion-panel-header>
        <app-state-view [loading]="history.loading()" [error]="history.error()" (retry)="history.load()">
          <div class="table-scroll">
            <table>
              <thead>
                <tr><th>Formation</th><th>Dernier score</th><th>Fois proposée</th><th>Dernière fois</th><th>État</th></tr>
              </thead>
              <tbody>
                @for (entry of history.data(); track entry.formationId) {
                  <tr>
                    <td><a [routerLink]="['/espace/formations', entry.formationId]">{{ entry.title }}</a></td>
                    <td>{{ (entry.score * 100).toFixed(0) }} %</td>
                    <td>{{ entry.timesRecommended }}</td>
                    <td>{{ entry.lastRecommendedAt | date: 'd MMM y' }}</td>
                    <td>{{ entry.current ? 'Dans la liste actuelle' : 'Ancienne' }}</td>
                  </tr>
                } @empty {
                  <tr><td colspan="5">Aucun historique.</td></tr>
                }
              </tbody>
            </table>
          </div>
        </app-state-view>
      </mat-expansion-panel>
    </div>
  `,
  styles: `
    .notice { margin-bottom: 20px; }
    .history { margin-top: 28px; }
    table { width: 100%; border-collapse: collapse; font-size: .9rem; }
    th, td { text-align: left; padding: 9px 12px 9px 0; border-bottom: 1px solid var(--line); }
  `,
})
export class RecommendationsPage {
  private readonly service = inject(RecommendationService);

  readonly list = loader(() => this.service.mine());
  readonly history = loader(() => this.service.history());

  constructor() {
    const notify = inject(NotifyService);
    inject(InteractionService).load().subscribe({ error: (error) => notify.error(error) });
    this.list.load();
  }

  refresh(): void {
    this.list.load(true);
  }
}
