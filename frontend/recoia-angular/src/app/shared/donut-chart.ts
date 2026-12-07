import { Component, computed, input } from '@angular/core';

export interface Segment {
  label: string;
  value: number;
  color: string;
}

/** Anneau en SVG : le périmètre vaut 100, chaque segment est un tiret de longueur = pourcentage. */
@Component({
  selector: 'app-donut-chart',
  template: `
    <svg viewBox="0 0 42 42" role="img" [attr.aria-label]="summary()">
      <circle class="background" cx="21" cy="21" r="15.915" />
      @for (arc of arcs(); track arc.label) {
        <circle cx="21" cy="21" r="15.915" [attr.stroke]="arc.color"
                [attr.stroke-dasharray]="arc.length + ' ' + (100 - arc.length)" [attr.stroke-dashoffset]="arc.offset" />
      }
      <text x="21" y="21">{{ total() }}</text>
      <text class="caption" x="21" y="26">{{ caption() }}</text>
    </svg>
    <ul>
      @for (arc of arcs(); track arc.label) {
        <li><span class="dot" [style.background]="arc.color"></span> {{ arc.label }} : <strong>{{ arc.value }}</strong> ({{ arc.length.toFixed(0) }} %)</li>
      }
    </ul>
  `,
  styles: `
    :host { display: flex; flex-wrap: wrap; align-items: center; gap: 24px; }
    svg { width: 170px; height: 170px; }
    circle { fill: none; stroke-width: 6; }
    .background { stroke: #eceefa; }
    text { text-anchor: middle; font-family: var(--display); font-size: 7px; font-weight: 700; fill: var(--ink); }
    .caption { font-family: var(--body); font-size: 3px; font-weight: 400; }
    ul { list-style: none; padding: 0; margin: 0; display: grid; gap: 8px; }
    .dot { display: inline-block; width: 11px; height: 11px; border-radius: 3px; margin-right: 4px; }
  `,
})
export class DonutChart {
  readonly segments = input.required<Segment[]>();
  readonly caption = input('au total');
  readonly total = computed(() => this.segments().reduce((sum, s) => sum + s.value, 0));
  readonly arcs = computed(() => {
    let start = 25; // 25 = début à midi
    return this.segments().map((segment) => {
      const length = this.total() ? (segment.value / this.total()) * 100 : 0;
      const arc = { ...segment, length, offset: start };
      start -= length;
      return arc;
    });
  });
  readonly summary = computed(() => this.segments().map((s) => `${s.label} : ${s.value}`).join(', '));
}
