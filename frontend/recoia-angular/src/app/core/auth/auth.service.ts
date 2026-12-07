import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthResponse, Registration, Role, User } from '../models';

const STORAGE_KEY = 'recoia.session';

/** Session de l'utilisateur : jeton JWT et profil, conservés dans le navigateur. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly session = signal<AuthResponse | null>(readSession());

  readonly user = computed(() => this.session()?.user ?? null);
  readonly isLoggedIn = computed(() => this.session() !== null);
  readonly role = computed<Role | null>(() => this.user()?.role ?? null);

  /** Jeton encore valide, ou null. */
  token(): string | null {
    const session = this.session();
    if (session && isExpired(session)) {
      this.clear();
      return null;
    }
    return session?.token ?? null;
  }

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/api/auth/login`, { email, password })
      .pipe(tap((response) => this.store(response)));
  }

  register(registration: Registration): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/api/auth/register`, registration)
      .pipe(tap((response) => this.store(response)));
  }

  updateUser(user: User): void {
    const session = this.session();
    if (session) {
      this.store({ ...session, user });
    }
  }

  logout(expired = false): void {
    this.clear();
    void this.router.navigate(['/connexion'], expired ? { queryParams: { expire: 1 } } : {});
  }

  homeUrl(): string {
    return this.role() === 'ADMIN' ? '/admin/tableau-de-bord' : '/espace/tableau-de-bord';
  }

  private store(response: AuthResponse): void {
    this.session.set(response);
    localStorage.setItem(STORAGE_KEY, JSON.stringify(response));
  }

  private clear(): void {
    this.session.set(null);
    localStorage.removeItem(STORAGE_KEY);
  }
}

function isExpired(session: AuthResponse): boolean {
  return new Date(session.expiresAt).getTime() <= Date.now();
}

function readSession(): AuthResponse | null {
  try {
    const session = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? 'null') as AuthResponse | null;
    return session && !isExpired(session) ? session : null;
  } catch {
    return null;
  }
}
