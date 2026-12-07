import { HttpClient } from '@angular/common/http';
import { computed, effect, inject, Injectable, signal, untracked } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../auth/auth.service';
import { MyInteractions, RatingSummary } from '../models';

const EMPTY: MyInteractions = { favoriteIds: [], ratings: [], feedbacks: [], recentConsultations: [] };

/**
 * Interactions de l'étudiant. L'état est partagé par des signaux :
 * un favori ajouté sur une carte apparaît immédiatement partout.
 */
@Injectable({ providedIn: 'root' })
export class InteractionService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/api/interactions`;
  private readonly state = signal<MyInteractions>(EMPTY);

  readonly mine = this.state.asReadonly();
  readonly favoriteIds = computed(() => new Set(this.state().favoriteIds));

  constructor() {
    const auth = inject(AuthService);
    // à chaque changement d'utilisateur, on oublie les données précédentes
    effect(() => {
      auth.user()?.id;
      untracked(() => this.state.set(EMPTY));
    });
  }

  load(): Observable<MyInteractions> {
    return this.http.get<MyInteractions>(`${this.url}/me`).pipe(tap((mine) => this.state.set(mine)));
  }

  ratingOf(formationId: number) {
    return this.state().ratings.find((r) => r.formationId === formationId) ?? null;
  }

  feedbackOf(formationId: number): boolean | null {
    return this.state().feedbacks.find((f) => f.formationId === formationId)?.liked ?? null;
  }

  recordView(formationId: number): Observable<void> {
    return this.http.post<void>(`${this.url}/consultations/${formationId}`, null);
  }

  summary(formationId: number): Observable<RatingSummary> {
    return this.http.get<RatingSummary>(`${this.url}/ratings/${formationId}/summary`);
  }

  setFavorite(formationId: number, favorite: boolean): Observable<void> {
    const url = `${this.url}/favorites/${formationId}`;
    const call = favorite ? this.http.put<void>(url, null) : this.http.delete<void>(url);
    return call.pipe(
      tap(() =>
        this.state.update((s) => {
          const others = s.favoriteIds.filter((id) => id !== formationId);
          return { ...s, favoriteIds: favorite ? [formationId, ...others] : others };
        }),
      ),
    );
  }

  rate(formationId: number, score: number, comment: string | null): Observable<unknown> {
    return this.http.put(`${this.url}/ratings/${formationId}`, { score, comment }).pipe(
      tap(() =>
        this.state.update((s) => ({
          ...s,
          ratings: [...s.ratings.filter((r) => r.formationId !== formationId), { formationId, score, comment }],
        })),
      ),
    );
  }

  removeRating(formationId: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/ratings/${formationId}`).pipe(
      tap(() =>
        this.state.update((s) => ({ ...s, ratings: s.ratings.filter((r) => r.formationId !== formationId) })),
      ),
    );
  }

  /** liked = null retire le retour donné précédemment. */
  setFeedback(formationId: number, liked: boolean | null): Observable<unknown> {
    const url = `${this.url}/feedbacks/${formationId}`;
    const call: Observable<unknown> = liked === null ? this.http.delete(url) : this.http.put(url, { liked });
    return call.pipe(
      tap(() =>
        this.state.update((s) => {
          const others = s.feedbacks.filter((f) => f.formationId !== formationId);
          return { ...s, feedbacks: liked === null ? others : [...others, { formationId, liked }] };
        }),
      ),
    );
  }
}
