import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../services/auth.service';

/**
 * Ajoute "Authorization: Bearer <jeton>" à chaque appel de l'API.
 * Si l'API répond 401 (jeton expiré ou invalide), on déconnecte l'utilisateur.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const token = auth.token;
  const requete = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(requete).pipe(
    catchError((erreur: HttpErrorResponse) => {
      const estConnexion = req.url.includes('/auth/login') || req.url.includes('/auth/inscription');
      if (erreur.status === 401 && !estConnexion) {
        auth.deconnecter();
      }
      return throwError(() => erreur);
    }),
  );
};
