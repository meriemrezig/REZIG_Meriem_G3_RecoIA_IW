import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { switchMap } from 'rxjs';
import { CatalogService } from '../../core/api/catalog.service';
import { InteractionService } from '../../core/api/interaction.service';
import { loader } from '../../core/loader';
import { EmptyState } from '../../shared/empty-state';
import { FormationCard } from '../../shared/formation-card';
import { StateView } from '../../shared/state-view';

@Component({
  selector: 'app-favorites-page',
  imports: [RouterLink, MatButtonModule, EmptyState, FormationCard, StateView],
  template: `
    <div class="page">
      <div class="page-head">
        <div>
          <h1>Mes favoris</h1>
          <p>Vos favoris orientent aussi vos recommandations.</p>
        </div>
      </div>
      <app-state-view [loading]="loaded.loading()" [error]="loaded.error()" (retry)="loaded.load()">
        @if (favorites().length) {
          <div class="grid-cards">
            @for (formation of favorites(); track formation.id) {
              <app-formation-card [formation]="formation" />
            }
          </div>
        } @else {
          <app-empty-state icon="favorite_border" title="Aucun favori">
            <p>Touchez le cœur d'une formation pour la retrouver ici.</p>
            <a mat-flat-button routerLink="/espace/catalogue">Parcourir le catalogue</a>
          </app-empty-state>
        }
      </app-state-view>
    </div>
  `,
})
export class FavoritesPage {
  private readonly catalog = inject(CatalogService);
  private readonly interactions = inject(InteractionService);

  readonly loaded = loader(() =>
    this.interactions.load().pipe(switchMap((mine) => this.catalog.byIds(mine.favoriteIds))),
  );
  /** Une formation retirée disparaît immédiatement de la liste. */
  readonly favorites = computed(() =>
    (this.loaded.data() ?? []).filter((f) => this.interactions.favoriteIds().has(f.id)),
  );

  constructor() {
    this.loaded.load();
  }
}
