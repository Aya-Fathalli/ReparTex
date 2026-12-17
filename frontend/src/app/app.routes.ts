import { Routes } from '@angular/router';

import { connecteGuard, inviteGuard, roleGuard } from './auth/auth.guards';
import { ConnexionComponent } from './components/connexion/connexion.component';
import { DemandeFormComponent } from './components/demande-form/demande-form.component';
import { DemandeListComponent } from './components/demande-list/demande-list.component';
import { InscriptionComponent } from './components/inscription/inscription.component';
import { UtilisateursComponent } from './components/utilisateurs/utilisateurs.component';

export const routes: Routes = [
  // Pages publiques
  { path: 'connexion', component: ConnexionComponent, canActivate: [inviteGuard], title: 'ReparTex — Connexion' },
  { path: 'inscription', component: InscriptionComponent, canActivate: [inviteGuard], title: 'ReparTex — Inscription' },

  // Pages protégées
  { path: 'demandes', component: DemandeListComponent, canActivate: [connecteGuard], title: 'ReparTex — Demandes' },
  {
    path: 'demandes/nouvelle',
    component: DemandeFormComponent,
    canActivate: [roleGuard('CLIENT', 'ADMIN')],
    title: 'ReparTex — Nouvelle demande',
  },
  {
    path: 'demandes/:id/modifier',
    component: DemandeFormComponent,
    canActivate: [roleGuard('CLIENT', 'ADMIN')],
    title: 'ReparTex — Modifier',
  },
  {
    path: 'utilisateurs',
    component: UtilisateursComponent,
    canActivate: [roleGuard('ADMIN')],
    title: 'ReparTex — Utilisateurs',
  },

  { path: '', pathMatch: 'full', redirectTo: 'demandes' },
  { path: '**', redirectTo: 'demandes' },
];
