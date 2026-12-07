import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { filter, switchMap } from 'rxjs';
import { CatalogService } from '../../core/api/catalog.service';
import { LEVELS, MODALITIES } from '../../core/labels';
import { loader } from '../../core/loader';
import { Formation } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { ConfirmData, ConfirmDialog } from '../../shared/confirm-dialog';
import { FilterValues, FormationFilters } from '../../shared/formation-filters';
import { MediaPipe } from '../../shared/media.pipe';
import { StateView } from '../../shared/state-view';

@Component({
  selector: 'app-admin-formations-page',
  imports: [RouterLink, MatButtonModule, MatIconModule, MatPaginatorModule, MatTableModule, MatTooltipModule,
    FormationFilters, MediaPipe, StateView],
  templateUrl: './formations.html',
  styles: `
    .table-scroll { background: var(--card); border: 1px solid var(--line); border-radius: var(--radius-l); }
    table { width: 100%; min-width: 720px; }
    .title { display: flex; align-items: center; gap: 12px; padding: 8px 0; }
    .title img { width: 64px; height: 36px; object-fit: cover; border-radius: 4px; }
    .row-actions { white-space: nowrap; text-align: right; }
    mat-paginator { background: transparent; margin-top: 12px; }
  `,
})
export class AdminFormationsPage {
  private readonly catalog = inject(CatalogService);
  private readonly dialog = inject(MatDialog);
  private readonly notify = inject(NotifyService);

  readonly columns = ['title', 'category', 'level', 'modality', 'duration', 'actions'];
  // le tableau Material ne type pas ses lignes : ces méthodes le font
  readonly levelOf = (f: Formation) => LEVELS[f.level];
  readonly modalityOf = (f: Formation) => MODALITIES[f.modality];
  readonly pageIndex = signal(0);
  readonly pageSize = signal(10);
  private filters: FilterValues = {
    search: '', categoryId: null, level: null, modality: null, maxDuration: null, sort: 'recent',
  };

  readonly categories = loader(() => this.catalog.categories());
  readonly result = loader(() =>
    this.catalog.search({ ...this.filters, page: this.pageIndex(), size: this.pageSize() }),
  );

  constructor() {
    this.categories.load();
    this.result.load();
  }

  applyFilters(filters: FilterValues): void {
    this.filters = filters;
    this.pageIndex.set(0);
    this.result.load(true);
  }

  paginate(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.result.load(true);
  }

  remove(formation: Formation): void {
    const data: ConfirmData = {
      title: 'Supprimer la formation ?',
      message: `« ${formation.title} » ne sera plus proposée aux étudiants.`,
      action: 'Supprimer',
    };
    this.dialog
      .open(ConfirmDialog, { data, width: '440px' })
      .afterClosed()
      .pipe(
        filter(Boolean),
        switchMap(() => this.catalog.delete(formation.id)),
      )
      .subscribe({
        next: () => {
          this.notify.success('Formation supprimée');
          // si la page devient vide, revenir à la précédente
          if (this.result.data()?.content.length === 1 && this.pageIndex() > 0) {
            this.pageIndex.update((i) => i - 1);
          }
          this.result.load(true);
        },
        error: (error) => this.notify.error(error),
      });
  }
}
