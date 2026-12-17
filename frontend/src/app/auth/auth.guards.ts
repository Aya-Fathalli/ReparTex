import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { Role } from '../models/utilisateur.model';
import { AuthService } from '../services/auth.service';

/** Page réservée aux utilisateurs connectés (sinon : page de connexion). */
export const connecteGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.connecte() ? true : inject(Router).createUrlTree(['/connexion']);
};

/** Page réservée à certains profils (sinon : retour à la liste des demandes). */
export const roleGuard = (...roles: Role[]): CanActivateFn => () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.connecte()) return router.createUrlTree(['/connexion']);
  return auth.aLeRole(...roles) ? true : router.createUrlTree(['/demandes']);
};

/** Pages de connexion/inscription : inutiles si on est déjà connecté. */
export const inviteGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.connecte() ? inject(Router).createUrlTree(['/demandes']) : true;
};
