import { Component, input, model } from '@angular/core';
import { COMMA, ENTER } from '@angular/cdk/keycodes';
import { MatChipInputEvent, MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';

/** Saisie d'une liste de mots (compétences, intérêts, mots-clés). Utilisation : [(tags)]="..." */
@Component({
  selector: 'app-tag-input',
  imports: [MatChipsModule, MatFormFieldModule, MatIconModule],
  template: `
    <mat-form-field appearance="outline">
      <mat-label>{{ label() }}</mat-label>
      <mat-chip-grid #grid [attr.aria-label]="label()">
        @for (tag of tags(); track tag) {
          <mat-chip-row (removed)="remove(tag)">
            {{ tag }}
            <button matChipRemove type="button" [attr.aria-label]="'Retirer ' + tag"><mat-icon>cancel</mat-icon></button>
          </mat-chip-row>
        }
      </mat-chip-grid>
      <input [placeholder]="placeholder()" [matChipInputFor]="grid" [matChipInputSeparatorKeyCodes]="separators"
             [matChipInputAddOnBlur]="true" (matChipInputTokenEnd)="add($event)" maxlength="80">
      <mat-hint>Validez chaque élément avec Entrée</mat-hint>
    </mat-form-field>
  `,
  styles: `:host { display: block; margin: 6px 0 12px; }`,
})
export class TagInput {
  readonly label = input.required<string>();
  readonly placeholder = input('');
  readonly tags = model<string[]>([]);
  readonly separators = [ENTER, COMMA];

  add(event: MatChipInputEvent): void {
    const value = event.value.trim();
    const exists = this.tags().some((t) => t.toLowerCase() === value.toLowerCase());
    if (value && !exists && this.tags().length < 20) {
      this.tags.update((tags) => [...tags, value]);
    }
    event.chipInput.clear();
  }

  remove(tag: string): void {
    this.tags.update((tags) => tags.filter((t) => t !== tag));
  }
}
