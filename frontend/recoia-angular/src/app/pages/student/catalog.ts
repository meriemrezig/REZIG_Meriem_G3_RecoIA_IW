import { Component, inject, signal } from '@angular/core';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { CatalogService } from '../../core/api/catalog.service';
import { InteractionService } from '../../core/api/interaction.service';
import { loader } from '../../core/loader';
import { NotifyService } from '../../core/notify.service';
import { EmptyState } from '../../shared/empty-state';
import { FilterValues, FormationFilters } from '../../shared/formation-filters';
import { FormationCard } from '../../shared/formation-card';
import { StateView } from '../../shared/state-view';

@Component({
  selector: 'app-catalog-page',
  imports: [MatPaginatorModule, EmptyState, FormationFilters, FormationCard, StateView],
  template: `
    <div class="page">
      <div class="page-head">
        <div>
          <h1>Catalogue des formations</h1>
          <p aria-live="polite">{{ result.data()?.totalElements ?? 0 }} formation(s) trouvée(s)</p>
        </div>
      </div>

      <app-formation-filters [categories]="categories.data() ?? []" (filtersChange)="filter($event)" />

      <app-state-view [loading]="result.loading()" [error]="result.error()" (retry)="result.load()">
        @if (result.data(); as page) {
          @if (page.content.length) {
            <div class="grid-cards">
              @for (formation of page.content; track formation.id) {
                <app-formation-card [formation]="formation" />
              }
            </div>
          } @else {
            <app-empty-state title="Aucune formation ne correspond">
              Élargissez la recherche ou réinitialisez les filtres.
            </app-empty-state>
          }
        }
      </app-state-view>

      <mat-paginator [length]="result.data()?.totalElements ?? 0" [pageIndex]="pageIndex()" [pageSize]="pageSize()"
                     [pageSizeOptions]="[12, 24, 48]" (page)="paginate($event)" aria-label="Pages du catalogue" />
    </div>
  `,
  styles: `mat-paginator { margin-top: 24px; background: transparent; }`,
})
export class CatalogPage {
  private readonly catalog = inject(CatalogService);

  readonly pageIndex = signal(0);
  readonly pageSize = signal(12);
  private filters: FilterValues = {
    search: '', categoryId: null, level: null, modality: null, maxDuration: null, sort: 'recent',
  };

  readonly categories = loader(() => this.catalog.categories());
  readonly result = loader(() =>
    this.catalog.search({ ...this.filters, page: this.pageIndex(), size: this.pageSize() }),
  );

  constructor() {
    const notify = inject(NotifyService);
    // l'état des favoris est nécessaire aux boutons des cartes
    inject(InteractionService).load().subscribe({ error: (error) => notify.error(error) });
    this.categories.load();
    this.result.load();
  }

  filter(filters: FilterValues): void {
    this.filters = filters;
    this.pageIndex.set(0);
    this.result.load();
  }

  paginate(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.result.load();
  }
}
