import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

import { environment } from '../../environments/environment';
import { AuthResponse, Role, Utilisateur } from '../models/utilisateur.model';

const CLE_SESSION = 'repartex.session';

/**
 * Gère la connexion : garde le jeton JWT et l'utilisateur connecté.
 * La session est mémorisée dans le navigateur pour survivre à un rechargement de page.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly url = `${environment.apiUrl}/auth`;

  private readonly session = signal<AuthResponse | null>(this.lireSession());

  readonly utilisateur = computed<Utilisateur | null>(() => this.session()?.utilisateur ?? null);
  readonly connecte = computed(() => this.session() !== null);
  readonly role = computed<Role | null>(() => this.utilisateur()?.role ?? null);

  get token(): string | null {
    return this.session()?.token ?? null;
  }

  connecter(email: string, motDePasse: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.url}/login`, { email, motDePasse })
      .pipe(tap((r) => this.ouvrirSession(r)));
  }

  inscrire(nom: string, email: string, motDePasse: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.url}/inscription`, { nom, email, motDePasse })
      .pipe(tap((r) => this.ouvrirSession(r)));
  }

  deconnecter(): void {
    this.session.set(null);
    try {
      localStorage.removeItem(CLE_SESSION);
    } catch {
      /* stockage indisponible : rien à faire */
    }
    this.router.navigate(['/connexion']);
  }

  aLeRole(...roles: Role[]): boolean {
    const role = this.role();
    return role !== null && roles.includes(role);
  }

  private ouvrirSession(reponse: AuthResponse): void {
    this.session.set(reponse);
    try {
      localStorage.setItem(CLE_SESSION, JSON.stringify(reponse));
    } catch {
      /* stockage indisponible : la session reste en mémoire */
    }
  }

  private lireSession(): AuthResponse | null {
    try {
      const brut = localStorage.getItem(CLE_SESSION);
      return brut ? (JSON.parse(brut) as AuthResponse) : null;
    } catch {
      return null;
    }
  }
}
