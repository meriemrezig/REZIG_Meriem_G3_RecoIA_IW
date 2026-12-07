import { Component, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-stat-tile',
  imports: [MatIconModule],
  template: `
    <mat-icon aria-hidden="true">{{ icon() }}</mat-icon>
    <div>
      <strong>{{ value() }}</strong>
      <span class="muted">{{ label() }}</span>
    </div>
  `,
  styles: `
    :host { display: flex; gap: 14px; align-items: center; background: var(--card); border: 1px solid var(--line); border-radius: var(--radius-l); padding: 16px 18px; }
    mat-icon { color: var(--blue); }
    div { display: grid; line-height: 1.25; }
    strong { font-family: var(--display); font-size: 1.7rem; font-variant-numeric: tabular-nums; }
    span { font-size: .85rem; }
  `,
})
export class StatTile {
  readonly icon = input.required<string>();
  readonly label = input.required<string>();
  readonly value = input.required<string | number>();
}
