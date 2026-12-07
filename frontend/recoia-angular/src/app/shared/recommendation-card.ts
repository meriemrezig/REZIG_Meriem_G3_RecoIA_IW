import { DecimalPipe } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LEVELS, MODALITIES } from '../core/labels';
import { Recommendation, ScoreDetails } from '../core/models';
import { AffinityGauge } from './affinity-gauge';
import { FavoriteButton } from './favorite-button';
import { FeedbackButtons } from './feedback-buttons';

const PARTS: [keyof ScoreDetails, string, number][] = [
  ['contentScore', 'Proximité avec votre profil (TF-IDF)', 1],
  ['favoriteBonus', 'Proximité avec vos favoris', 1],
  ['ratingBonus', 'Proximité avec vos formations bien notées', 1],
  ['likedBonus', 'Proximité avec vos réponses « Me convient »', 1],
  ['preferenceBonus', 'Niveau, modalité et durée souhaités', 1],
  ['qualityBonus', 'Note des autres étudiants', 1],
  ['rejectionPenalty', 'Proximité avec des formations rejetées', -1],
  ['seenPenalty', 'Formation déjà consultée ou connue', -1],
];

@Component({
  selector: 'app-recommendation-card',
  imports: [DecimalPipe, RouterLink, AffinityGauge, FavoriteButton, FeedbackButtons],
  template: `
    @let item = recommendation();
    <app-affinity-gauge [score]="item.score" [cosine]="item.cosineSimilarity" />
    <div class="content">
      <header>
        <div>
          <h3><a [routerLink]="['/espace/formations', item.formation.id]">{{ item.formation.title }}</a></h3>
          <span class="muted">{{ item.formation.categoryName }}, {{ levels[item.formation.level] }},
            {{ modalities[item.formation.modality] }}, {{ item.formation.durationHours }} h</span>
        </div>
        <app-favorite-button [formationId]="item.formation.id" (changed)="changed.emit()" />
      </header>
      <p>{{ item.explanation }}</p>
      @if (item.matchedTerms.length) {
        <ul class="tags" aria-label="Mots communs avec votre profil">
          @for (term of item.matchedTerms; track term) { <li class="tag match">{{ term }}</li> }
        </ul>
      }
      <details>
        <summary>Comment ce score est calculé</summary>
        <dl>
          @for (part of parts(); track part.label) {
            <div><dt>{{ part.label }}</dt><dd [class.negative]="part.points < 0">{{ part.points > 0 ? '+' : '' }}{{ part.points }} pts</dd></div>
          }
          <div><dt>Similarité cosinus brute</dt><dd>{{ item.cosineSimilarity | number: '1.3-3' }}</dd></div>
        </dl>
      </details>
      <app-feedback-buttons [formationId]="item.formation.id" (changed)="changed.emit()" />
    </div>
  `,
  styles: `
    :host { display: grid; grid-template-columns: auto minmax(0, 1fr); gap: 18px; background: var(--card); border: 1px solid var(--line); border-radius: var(--radius-l); padding: 20px; }
    .content { display: grid; gap: 10px; align-content: start; }
    header { display: flex; justify-content: space-between; gap: 8px; align-items: flex-start; }
    h3 { margin: 0; font-size: 1.15rem; }
    h3 a { color: inherit; text-decoration: none; }
    h3 a:hover { text-decoration: underline; }
    p { margin: 0; }
    header span { font-size: .88rem; }
    summary { cursor: pointer; color: var(--blue); font-size: .9rem; }
    dl { margin: 8px 0 0; max-width: 460px; font-size: .88rem; }
    dl div { display: flex; justify-content: space-between; gap: 12px; padding: 3px 0; border-bottom: 1px solid var(--line); }
    dd { margin: 0; font-variant-numeric: tabular-nums; white-space: nowrap; }
    .negative { color: var(--rose); }
    @media (max-width: 560px) { :host { grid-template-columns: 1fr; justify-items: start; } }
  `,
})
export class RecommendationCard {
  readonly recommendation = input.required<Recommendation>();
  /** Émis après un favori ou un retour : la page peut recalculer la liste. */
  readonly changed = output<void>();
  readonly levels = LEVELS;
  readonly modalities = MODALITIES;
  readonly parts = computed(() =>
    PARTS.map(([key, label, sign]) => ({
      label,
      points: sign * Math.round(this.recommendation().details[key] * 100),
    })).filter((part) => part.points !== 0),
  );
}
