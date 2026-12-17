import { Routes } from '@angular/router';

import { DemandeFormComponent } from './components/demande-form/demande-form.component';
import { DemandeListComponent } from './components/demande-list/demande-list.component';

export const routes: Routes = [
  { path: '', component: DemandeListComponent, title: 'ReparTex — Demandes' },
  { path: 'demandes/nouvelle', component: DemandeFormComponent, title: 'ReparTex — Nouvelle demande' },
  { path: 'demandes/:id/modifier', component: DemandeFormComponent, title: 'ReparTex — Modifier' },
  { path: '**', redirectTo: '' },
];
