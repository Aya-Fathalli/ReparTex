import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Atelier } from '../models/atelier.model';

/** Appels à l'API REST /api/ateliers. */
@Injectable({ providedIn: 'root' })
export class AtelierService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/ateliers`;

  lister(): Observable<Atelier[]> {
    return this.http.get<Atelier[]>(this.url);
  }
}
