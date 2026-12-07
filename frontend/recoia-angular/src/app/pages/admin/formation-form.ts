import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { of, tap } from 'rxjs';
import { CatalogService } from '../../core/api/catalog.service';
import { errorMessage } from '../../core/errors';
import { LEVEL_OPTIONS, MODALITY_OPTIONS } from '../../core/labels';
import { loader } from '../../core/loader';
import { Formation, FormationInput, Level, Modality } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { MediaPipe } from '../../shared/media.pipe';
import { StateView } from '../../shared/state-view';
import { TagInput } from '../../shared/tag-input';

/** Même règle que le backend : vide, chemin interne ou adresse http(s). */
const URL_PATTERN = /^(\/[^/].*|https?:\/\/.+)$/;
const MAX_IMAGE_BYTES = 5 * 1024 * 1024; // limite du catalog-service

/** Ajout (/admin/formations/nouvelle) et modification (/admin/formations/:id/modifier). */
@Component({
  selector: 'app-formation-form-page',
  imports: [ReactiveFormsModule, RouterLink, MatButtonModule, MatFormFieldModule, MatIconModule, MatInputModule,
    MatSelectModule, MediaPipe, StateView, TagInput],
  templateUrl: './formation-form.html',
  styles: `
    .narrow { max-width: 860px; }
    .image { display: flex; flex-wrap: wrap; gap: 16px; align-items: center; margin-bottom: 16px; }
    .image img { width: 220px; aspect-ratio: 16 / 9; object-fit: cover; border-radius: var(--radius-s); border: 1px solid var(--line); }
    .new-category { display: flex; gap: 10px; align-items: flex-start; }
    .new-category mat-form-field { flex: 1; min-width: 0; }
    .new-category button { margin-top: 8px; }
  `,
})
export class FormationFormPage implements OnInit {
  private readonly catalog = inject(CatalogService);
  private readonly router = inject(Router);
  private readonly notify = inject(NotifyService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input<string>();
  readonly editing = computed(() => this.id() !== undefined);
  readonly levels = LEVEL_OPTIONS;
  readonly modalities = MODALITY_OPTIONS;
  readonly saving = signal(false);
  readonly uploading = signal(false);
  readonly error = signal<string | null>(null);
  readonly newCategory = signal('');

  readonly form = this.fb.group({
    title: ['', [Validators.required, Validators.maxLength(200)]],
    description: ['', [Validators.required, Validators.maxLength(4000)]],
    categoryId: this.fb.control<number | null>(null, Validators.required),
    level: this.fb.control<Level | null>(null, Validators.required),
    modality: this.fb.control<Modality | null>(null, Validators.required),
    durationHours: this.fb.control<number | null>(null, [Validators.required, Validators.min(1), Validators.max(2000)]),
    provider: ['', [Validators.required, Validators.maxLength(160)]],
    language: ['Français', [Validators.required, Validators.maxLength(40)]],
    imageUrl: ['', [Validators.maxLength(500), Validators.pattern(URL_PATTERN)]],
    videoUrl: ['', [Validators.maxLength(500), Validators.pattern(URL_PATTERN)]],
    keywords: this.fb.control<string[]>([]),
  });

  readonly categories = loader(() => this.catalog.categories());
  readonly formation = loader(() => {
    const id = this.id();
    if (id === undefined) {
      return of(null as Formation | null);
    }
    return this.catalog.get(Number(id)).pipe(
      tap((f) => this.form.reset({ ...f, imageUrl: f.imageUrl ?? '', videoUrl: f.videoUrl ?? '' })),
    );
  });

  ngOnInit(): void {
    this.categories.load();
    this.formation.load();
  }

  upload(event: Event): void {
    const field = event.target as HTMLInputElement;
    const file = field.files?.[0];
    field.value = ''; // permet de choisir à nouveau le même fichier
    if (!file) {
      return;
    }
    if (file.size > MAX_IMAGE_BYTES) {
      this.error.set("L'image dépasse 5 Mo.");
      return;
    }
    this.uploading.set(true);
    this.error.set(null);
    this.catalog.uploadImage(file).subscribe({
      next: ({ url }) => {
        this.uploading.set(false);
        this.form.controls.imageUrl.setValue(url);
        this.notify.success('Image envoyée. Enregistrez la formation pour la conserver.');
      },
      error: (error) => {
        this.uploading.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }

  addCategory(): void {
    const name = this.newCategory().trim();
    if (!name) {
      return;
    }
    this.catalog.createCategory(name).subscribe({
      next: (category) => {
        this.categories.data.update((list) => [...(list ?? []), category]);
        this.form.controls.categoryId.setValue(category.id);
        this.newCategory.set('');
        this.notify.success('Catégorie ajoutée');
      },
      error: (error) => this.notify.error(error),
    });
  }

  setKeywords(keywords: string[]): void {
    this.form.controls.keywords.setValue(keywords);
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('Corrigez les champs signalés en rouge.');
      return;
    }
    const value = this.form.getRawValue() as FormationInput; // les validateurs excluent les valeurs nulles
    const id = this.id();
    const call = id === undefined ? this.catalog.create(value) : this.catalog.update(Number(id), value);
    this.saving.set(true);
    this.error.set(null);
    call.subscribe({
      next: () => {
        this.notify.success(id === undefined ? 'Formation ajoutée' : 'Formation enregistrée');
        void this.router.navigate(['/admin/formations']);
      },
      error: (error) => {
        this.saving.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }
}
