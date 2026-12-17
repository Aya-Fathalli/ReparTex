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
import { DemandeService } from '../../services/demande.service';

/** Page d'accueil : liste des demandes, filtres, statistiques et actions. */
@Component({
  selector: 'app-demande-list',
  standalone: true,
  imports: [RouterLink, FormsModule, DatePipe, DecimalPipe],
  templateUrl: './demande-list.component.html',
  styleUrl: './demande-list.component.css',
})
export class DemandeListComponent implements OnInit {
  private readonly service = inject(DemandeService);

  readonly vetements = LIBELLES_VETEMENT;
  readonly degats = LIBELLES_DEGAT;
  readonly statuts = LIBELLES_STATUT;
  readonly listeStatuts = Object.keys(LIBELLES_STATUT) as Statut[];

  readonly demandes = signal<DemandeReparation[]>([]);
  readonly chargement = signal(true);
  readonly erreur = signal<string | null>(null);

  filtreStatut: Statut | '' = '';
  recherche = signal('');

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
      error: () => {
        this.erreur.set("Impossible de joindre l'API. Le backend est-il lancé sur le port 8080 ?");
        this.chargement.set(false);
      },
    });
  }

  suivants(statut: Statut): Statut[] {
    return TRANSITIONS[statut];
  }

  changerStatut(demande: DemandeReparation, statut: Statut): void {
    this.service.changerStatut(demande.id, statut).subscribe({
      next: () => this.charger(),
      error: (e) => this.erreur.set(e.error?.message ?? 'Changement de statut impossible'),
    });
  }

  supprimer(demande: DemandeReparation): void {
    if (!confirm(`Supprimer la demande de ${demande.nomClient} ?`)) return;
    this.service.supprimer(demande.id).subscribe({
      next: () => this.charger(),
      error: () => this.erreur.set('Suppression impossible'),
    });
  }

  difficulte(score?: number | null): string {
    return score ? '●'.repeat(score) + '○'.repeat(5 - score) : '—';
  }
}
