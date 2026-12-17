import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import {
  DemandeReparation,
  DemandeReparationRequest,
  Estimation,
  Statut,
  TypeDegat,
  TypeVetement,
} from '../models/demande.model';

/** Appels à l'API REST /api/demandes (le jeton est ajouté par l'intercepteur). */
@Injectable({ providedIn: 'root' })
export class DemandeService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/demandes`;

  lister(statut?: Statut | ''): Observable<DemandeReparation[]> {
    const params = statut ? new HttpParams().set('statut', statut) : undefined;
    return this.http.get<DemandeReparation[]>(this.url, { params });
  }

  trouver(id: number): Observable<DemandeReparation> {
    return this.http.get<DemandeReparation>(`${this.url}/${id}`);
  }

  creer(demande: DemandeReparationRequest): Observable<DemandeReparation> {
    return this.http.post<DemandeReparation>(this.url, demande);
  }

  modifier(id: number, demande: DemandeReparationRequest): Observable<DemandeReparation> {
    return this.http.put<DemandeReparation>(`${this.url}/${id}`, demande);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  changerStatut(id: number, statut: Statut): Observable<DemandeReparation> {
    return this.http.patch<DemandeReparation>(`${this.url}/${id}/statut`, { statut });
  }

  /** Estimation en direct, sans enregistrer (null si le service IA est indisponible). */
  estimer(typeVetement: TypeVetement, typeDegat: TypeDegat, description: string): Observable<Estimation | null> {
    return this.http.post<Estimation | null>(`${environment.apiUrl}/estimation`, {
      typeVetement,
      typeDegat,
      description,
    });
  }
}
