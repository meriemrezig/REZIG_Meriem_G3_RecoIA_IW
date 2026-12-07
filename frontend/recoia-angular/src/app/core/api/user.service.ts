import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../auth/auth.service';
import { ProfileUpdate, User } from '../models';

@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  private readonly url = `${environment.apiUrl}/api/users/me`;

  me(): Observable<User> {
    return this.http.get<User>(this.url);
  }

  update(profile: ProfileUpdate): Observable<User> {
    return this.http.put<User>(this.url, profile).pipe(tap((user) => this.auth.updateUser(user)));
  }

  changePassword(currentPassword: string, newPassword: string): Observable<void> {
    return this.http.put<void>(`${this.url}/password`, { currentPassword, newPassword });
  }
}
