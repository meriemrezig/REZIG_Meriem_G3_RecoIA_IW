import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Role } from '../models';
import { AuthService } from './auth.service';

/**
 * Protège l'affichage des pages. La vraie sécurité est côté serveur :
 * la passerelle et chaque microservice vérifient le jeton et le rôle.
 */
export function roleGuard(role: Role): CanActivateFn {
  return (_route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (!auth.token()) {
      return router.createUrlTree(['/connexion'], { queryParams: { retour: state.url } });
    }
    return auth.role() === role ? true : router.parseUrl(auth.homeUrl());
  };
}

/** Un utilisateur déjà connecté n'a rien à faire sur les pages de connexion et d'inscription. */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.token() ? inject(Router).parseUrl(auth.homeUrl()) : true;
};
