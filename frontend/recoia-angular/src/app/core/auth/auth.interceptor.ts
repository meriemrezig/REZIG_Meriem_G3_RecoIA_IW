import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { NotifyService } from '../notify.service';
import { AuthService } from './auth.service';

/** Ajoute le jeton aux appels de l'API et gère les réponses 401 et 403. */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const notify = inject(NotifyService);

  const isApi = request.url.startsWith(environment.apiUrl);
  const isPublic = request.url.includes('/api/auth/') || request.url.includes('/api/catalog/public/');
  const token = isApi && !isPublic ? auth.token() : null;
  const outgoing = token ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request;

  return next(outgoing).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && !isPublic) {
        auth.logout(true);
      } else if (error.status === 403) {
        notify.error(error);
      }
      return throwError(() => error);
    }),
  );
};
