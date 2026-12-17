import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { LIBELLES_ROLE, Role, Utilisateur } from '../../models/utilisateur.model';
import { AuthService } from '../../services/auth.service';
import { UtilisateurService } from '../../services/utilisateur.service';

/** Page admin : liste des comptes, création (atelier, admin, client) et suppression. */
@Component({
  selector: 'app-utilisateurs',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './utilisateurs.component.html',
  styleUrl: './utilisateurs.component.css',
})
export class UtilisateursComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(UtilisateurService);
  readonly auth = inject(AuthService);

  readonly roles = LIBELLES_ROLE;
  readonly listeRoles = Object.keys(LIBELLES_ROLE) as Role[];
  readonly utilisateurs = signal<Utilisateur[]>([]);
  readonly erreur = signal<string | null>(null);
  readonly succes = signal<string | null>(null);
  readonly envoi = signal(false);

  readonly form = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required, Validators.minLength(6)]],
    role: ['ATELIER' as Role, Validators.required],
  });

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.service.lister().subscribe({
      next: (u) => this.utilisateurs.set(u),
      error: () => this.erreur.set('Impossible de charger les utilisateurs'),
    });
  }

  nombre(role: Role): number {
    return this.utilisateurs().filter((u) => u.role === role).length;
  }

  creer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.envoi.set(true);
    this.erreur.set(null);
    this.succes.set(null);
    this.service.creer(this.form.getRawValue()).subscribe({
      next: (u) => {
        this.succes.set(`Compte « ${u.nom} » créé (${this.roles[u.role]}).`);
        this.form.reset({ nom: '', email: '', motDePasse: '', role: 'ATELIER' });
        this.envoi.set(false);
        this.charger();
      },
      error: (e) => {
        this.erreur.set(e.error?.message ?? 'Création impossible');
        this.envoi.set(false);
      },
    });
  }

  supprimer(u: Utilisateur): void {
    const avertissement = u.role === 'CLIENT' ? '\nSes demandes seront aussi supprimées.' : '';
    if (!confirm(`Supprimer le compte de ${u.nom} ?${avertissement}`)) return;
    this.service.supprimer(u.id).subscribe({
      next: () => this.charger(),
      error: (e) => this.erreur.set(e.error?.message ?? 'Suppression impossible'),
    });
  }
}
