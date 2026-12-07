import { DestroyRef, inject, signal } from '@angular/core';
import { Observable, Subscription } from 'rxjs';
import { errorMessage } from './errors';

/** État d'un chargement : données, indicateur d'attente et message d'erreur. */
export class Loader<T> {
  readonly data = signal<T | null>(null);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  private subscription?: Subscription;

  constructor(private readonly source: () => Observable<T>) {}

  /** silent = true actualise les données sans masquer celles déjà affichées. */
  load(silent = false): void {
    this.subscription?.unsubscribe(); // une réponse plus ancienne ne doit pas écraser la nouvelle
    this.loading.set(!silent || this.data() === null);
    this.error.set(null);
    this.subscription = this.source().subscribe({
      next: (data) => {
        this.data.set(data);
        this.loading.set(false);
      },
      error: (error) => {
        this.error.set(errorMessage(error));
        this.loading.set(false);
      },
    });
  }

  cancel(): void {
    this.subscription?.unsubscribe();
  }
}

/** À appeler dans un composant : l'abonnement est annulé quand le composant disparaît. */
export function loader<T>(source: () => Observable<T>): Loader<T> {
  const result = new Loader(source);
  inject(DestroyRef).onDestroy(() => result.cancel());
  return result;
}
