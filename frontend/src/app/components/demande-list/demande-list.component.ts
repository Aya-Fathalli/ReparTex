import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import {
  DemandeReparation,
  LIBELLES_DEGAT,
  LIBELLES_STATUT,
  LIBELLES_VETEMENT,
  Statut,
  TRANSITIONS,
} from '../../models/demande.model';
import { AuthService } from '../../services/auth.service';
import { DemandeService } from '../../services/demande.service';

/**
 * Liste des demandes, adaptée au profil :
 * - CLIENT  : ses demandes ; modifier/supprimer si déposée ; annuler si pas encore en cours.
 * - ATELIER : toutes les demandes ; boutons pour faire avancer le statut.
 * - ADMIN   : tout.
 */
@Component({
  selector: 'app-demande-list',
  standalone: true,
  imports: [RouterLink, FormsModule, DatePipe, DecimalPipe],
  templateUrl: './demande-list.component.html',
  styleUrl: './demande-list.component.css',
})
export class DemandeListComponent implements OnInit {
  private readonly service = inject(DemandeService);
  readonly auth = inject(AuthService);

  readonly vetements = LIBELLES_VETEMENT;
  readonly degats = LIBELLES_DEGAT;
  readonly statuts = LIBELLES_STATUT;
  readonly listeStatuts = Object.keys(LIBELLES_STATUT) as Statut[];

  readonly demandes = signal<DemandeReparation[]>([]);
  readonly chargement = signal(true);
  readonly erreur = signal<string | null>(null);

  filtreStatut: Statut | '' = '';
  recherche = signal('');

  readonly estClient = computed(() => this.auth.role() === 'CLIENT');
  readonly estAtelier = computed(() => this.auth.role() === 'ATELIER');
  readonly estAdmin = computed(() => this.auth.role() === 'ADMIN');

  readonly titre = computed(() => (this.estClient() ? 'Mes demandes' : 'Demandes de réparation'));
  readonly sousTitre = computed(() => {
    if (this.estClient()) return 'Suivez vos vêtements, du dépôt à la réparation.';
    if (this.estAtelier()) return "Prenez en charge les demandes et faites avancer les réparations.";
    return "Vue d'ensemble de toutes les demandes.";
  });

  /** Liste filtrée par la barre de recherche (nom du client ou vêtement). */
  readonly demandesAffichees = computed(() => {
    const texte = this.recherche().trim().toLowerCase();
    if (!texte) return this.demandes();
    return this.demandes().filter(
      (d) =>
        d.nomClient.toLowerCase().includes(texte) ||
        this.vetements[d.typeVetement].toLowerCase().includes(texte),
    );
  });

  /** Nombre de demandes par statut, pour les cartes de statistiques. */
  readonly stats = computed(() => {
    const compte: Partial<Record<Statut, number>> = {};
    for (const d of this.demandes()) compte[d.statut] = (compte[d.statut] ?? 0) + 1;
    return compte;
  });

  /** Montant total estimé des réparations terminées (atelier / admin). */
  readonly totalTermine = computed(() =>
    this.demandes()
      .filter((d) => d.statut === 'TERMINEE')
      .reduce((total, d) => total + (d.prixEstime ?? 0), 0),
  );

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.chargement.set(true);
    this.erreur.set(null);
    this.service.lister(this.filtreStatut).subscribe({
      next: (data) => {
        this.demandes.set(data);
        this.chargement.set(false);
      },
      error: (e) => {
        this.erreur.set(
          e.status === 0
            ? "Impossible de joindre l'API. Le backend est-il lancé sur le port 8080 ?"
            : e.error?.message ?? 'Erreur de chargement',
        );
        this.chargement.set(false);
      },
    });
  }

  /** Boutons de statut proposés selon le profil. */
  actionsStatut(d: DemandeReparation): Statut[] {
    const suivants = TRANSITIONS[d.statut];
    if (this.estClient()) {
      return suivants.filter((s) => s === 'ANNULEE' && (d.statut === 'DEPOSEE' || d.statut === 'ACCEPTEE'));
    }
    return suivants;
  }

  libelleAction(s: Statut): string {
    const libelles: Record<Statut, string> = {
      DEPOSEE: 'Déposer',
      ACCEPTEE: 'Accepter',
      EN_COURS: 'Commencer',
      TERMINEE: 'Terminer',
      ANNULEE: 'Annuler',
    };
    return libelles[s];
  }

  peutModifier(d: DemandeReparation): boolean {
    return this.estAdmin() || (this.estClient() && d.statut === 'DEPOSEE');
  }

  changerStatut(demande: DemandeReparation, statut: Statut): void {
    if (statut === 'ANNULEE' && !confirm(`Annuler la demande de ${demande.nomClient} ?`)) return;
    this.service.changerStatut(demande.id, statut).subscribe({
      next: () => this.charger(),
      error: (e) => this.erreur.set(e.error?.message ?? 'Changement de statut impossible'),
    });
  }

  supprimer(demande: DemandeReparation): void {
    if (!confirm(`Supprimer définitivement la demande de ${demande.nomClient} ?`)) return;
    this.service.supprimer(demande.id).subscribe({
      next: () => this.charger(),
      error: (e) => this.erreur.set(e.error?.message ?? 'Suppression impossible'),
    });
  }

  difficulte(score?: number | null): string {
    return score ? '●'.repeat(score) + '○'.repeat(5 - score) : '—';
  }
}
