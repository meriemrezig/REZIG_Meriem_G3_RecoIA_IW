import { Component, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-empty-state',
  imports: [MatIconModule],
  template: `
    <mat-icon aria-hidden="true">{{ icon() }}</mat-icon>
    <h3>{{ title() }}</h3>
    <div class="muted"><ng-content /></div>
  `,
  styles: `
    :host { display: grid; justify-items: center; gap: 6px; padding: 40px 16px; text-align: center; border: 2px dashed var(--line); border-radius: var(--radius-l); }
    mat-icon { font-size: 36px; width: 36px; height: 36px; color: var(--blue); }
  `,
})
export class EmptyState {
  readonly icon = input('search_off');
  readonly title = input.required<string>();
}
