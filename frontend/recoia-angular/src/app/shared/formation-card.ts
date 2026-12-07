import { Component, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LEVELS, MODALITIES } from '../core/labels';
import { Formation } from '../core/models';
import { FavoriteButton } from './favorite-button';
import { MediaPipe } from './media.pipe';

export type CardFormation = Pick<Formation,
  'id' | 'title' | 'description' | 'categoryName' | 'level' | 'modality' | 'durationHours' | 'provider' | 'imageUrl'>;

@Component({
  selector: 'app-formation-card',
  imports: [RouterLink, FavoriteButton, MediaPipe],
  template: `
    @let f = formation();
    <img [src]="f.imageUrl | media" alt="" loading="lazy" width="640" height="360">
    <div class="body">
      <span class="category">{{ f.categoryName }}</span>
      <h3>
        @if (interactive()) {
          <a [routerLink]="['/espace/formations', f.id]">{{ f.title }}</a>
        } @else {
          {{ f.title }}
        }
      </h3>
      <p class="description">{{ f.description }}</p>
      <ul class="tags">
        <li class="tag">{{ levels[f.level] }}</li>
        <li class="tag">{{ modalities[f.modality] }}</li>
        <li class="tag">{{ f.durationHours }} h</li>
      </ul>
      <footer>
        <span class="muted">{{ f.provider }}</span>
        @if (interactive()) {
          <app-favorite-button [formationId]="f.id" (changed)="favoriteChanged.emit($event)" />
        }
      </footer>
    </div>
  `,
  styles: `
    :host { display: flex; flex-direction: column; background: var(--card); border: 1px solid var(--line); border-radius: var(--radius-l); overflow: hidden; }
    img { width: 100%; height: auto; aspect-ratio: 16 / 9; object-fit: cover; }
    .body { display: flex; flex-direction: column; gap: 8px; padding: 14px 16px 10px; flex: 1; }
    .category { color: var(--blue); font-size: .82rem; font-weight: 600; }
    h3 { margin: 0; }
    h3 a { color: inherit; text-decoration: none; }
    h3 a:hover { text-decoration: underline; }
    .description { display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; margin: 0; font-size: .92rem; color: var(--ink-soft); }
    footer { display: flex; align-items: center; justify-content: space-between; gap: 8px; margin-top: auto; min-height: 44px; font-size: .85rem; }
  `,
})
export class FormationCard {
  readonly formation = input.required<CardFormation>();
  /** false sur la page publique : pas de lien ni de favori sans compte. */
  readonly interactive = input(true);
  readonly favoriteChanged = output<boolean>();
  readonly levels = LEVELS;
  readonly modalities = MODALITIES;
}
