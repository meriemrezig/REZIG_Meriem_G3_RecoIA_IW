import { DatePipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';

export interface TrendPoint {
  date: string;
  value: number;
}

const WIDTH = 600;
const HEIGHT = 190;
const LEFT = 44;
const BOTTOM = 160;

/** Courbe d'évolution d'un indicateur, dessinée en SVG. */
@Component({
  selector: 'app-trend-chart',
  imports: [DatePipe],
  template: `
    <figure>
      <figcaption>{{ title() }}</figcaption>
      @if (points().length > 1) {
        <svg [attr.viewBox]="'0 0 ' + width + ' ' + height" role="img" [attr.aria-label]="summary()">
          @for (line of gridLines(); track line.y) {
            <line class="grid" [attr.x1]="left" [attr.x2]="width - 8" [attr.y1]="line.y" [attr.y2]="line.y" />
            <text class="axis" [attr.x]="left - 8" [attr.y]="line.y + 4">{{ line.value }}</text>
          }
          <polyline [attr.points]="polyline()" [attr.stroke]="color()" />
          @for (p of coordinates(); track p.date) {
            <circle [attr.cx]="p.x" [attr.cy]="p.y" r="4" [attr.fill]="color()"><title>{{ p.date | date: 'd MMM y' }} : {{ p.value }}</title></circle>
          }
          <text class="date start" [attr.x]="left" [attr.y]="height - 8">{{ points()[0].date | date: 'd MMM' }}</text>
          <text class="date end" [attr.x]="width - 8" [attr.y]="height - 8">{{ points()[points().length - 1].date | date: 'd MMM' }}</text>
        </svg>
      } @else {
        <p class="muted">Au moins deux relevés sont nécessaires pour tracer la courbe.</p>
      }
    </figure>
  `,
  styles: `
    :host { display: block; }
    figure { margin: 0; }
    figcaption { font-weight: 600; margin-bottom: 8px; }
    svg { width: 100%; height: auto; }
    .grid { stroke: var(--line); }
    polyline { fill: none; stroke-width: 3; stroke-linejoin: round; }
    text { font-size: 12px; fill: var(--ink-soft); }
    .axis, .end { text-anchor: end; }
  `,
})
export class TrendChart {
  readonly title = input.required<string>();
  readonly points = input.required<TrendPoint[]>();
  readonly color = input('var(--blue)');
  readonly width = WIDTH;
  readonly height = HEIGHT;
  readonly left = LEFT;
  private readonly max = computed(() => {
    const highest = Math.max(1, ...this.points().map((p) => p.value));
    const step = Math.max(1, 10 ** Math.floor(Math.log10(highest)) / 2);
    return Math.ceil(highest / step) * step;
  });
  readonly gridLines = computed(() =>
    [0, 0.5, 1].map((ratio) => ({ y: this.y(this.max() * ratio), value: Math.round(this.max() * ratio) })),
  );
  readonly coordinates = computed(() => {
    const times = this.points().map((p) => new Date(p.date).getTime());
    const first = times[0];
    const span = Math.max(1, times[times.length - 1] - first);
    return this.points().map((p, i) => ({
      ...p,
      x: LEFT + ((times[i] - first) / span) * (WIDTH - LEFT - 12),
      y: this.y(p.value),
    }));
  });
  readonly polyline = computed(() => this.coordinates().map((p) => `${p.x},${p.y}`).join(' '));
  readonly summary = computed(() => {
    const p = this.points();
    return `${this.title()} : de ${p[0]?.value} à ${p[p.length - 1]?.value}`;
  });

  private y(value: number): number {
    return BOTTOM - (value / this.max()) * (BOTTOM - 14);
  }
}
