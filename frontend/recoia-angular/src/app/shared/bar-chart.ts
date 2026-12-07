import { Component, computed, input } from '@angular/core';

export interface BarItem {
  label: string;
  value: number;
}

/** Barres horizontales : les libellés longs restent lisibles et chaque valeur est écrite. */
@Component({
  selector: 'app-bar-chart',
  template: `
    @if (items().length) {
      <ol [attr.aria-label]="title()">
        @for (item of items(); track $index) {
          <li>
            <span class="label">{{ item.label }}</span>
            <span class="value">{{ item.value }} {{ unit() }}</span>
            <span class="track" aria-hidden="true"><span [style.width.%]="(item.value / max()) * 100" [style.background]="color()"></span></span>
          </li>
        }
      </ol>
    } @else {
      <p class="muted">Pas encore de données.</p>
    }
  `,
  styles: `
    :host { display: block; }
    ol { list-style: none; margin: 0; padding: 0; display: grid; gap: 12px; }
    li { display: grid; grid-template-columns: minmax(0, 1fr) auto; gap: 4px 12px; font-size: .9rem; }
    .label { overflow-wrap: anywhere; }
    .value { font-variant-numeric: tabular-nums; color: var(--ink-soft); }
    .track { grid-column: 1 / -1; height: 8px; background: #eceefa; border-radius: 4px; overflow: hidden; }
    .track span { display: block; height: 100%; border-radius: 4px; }
  `,
})
export class BarChart {
  readonly title = input.required<string>();
  readonly items = input.required<BarItem[]>();
  readonly unit = input('');
  readonly color = input('var(--blue)');
  readonly max = computed(() => Math.max(1, ...this.items().map((i) => i.value)));
}
