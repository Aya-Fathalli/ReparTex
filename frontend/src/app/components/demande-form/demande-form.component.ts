import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Atelier } from '../../models/atelier.model';
import {
  DemandeReparationRequest,
  LIBELLES_DEGAT,
  LIBELLES_VETEMENT,
  TypeDegat,
  TypeVetement,
} from '../../models/demande.model';
import { AtelierService } from '../../services/atelier.service';
import { DemandeService } from '../../services/demande.service';

/** Formulaire de création et de modification d'une demande. */
@Component({
  selector: 'app-demande-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './demande-form.component.html',
  styleUrl: './demande-form.component.css',
})
export class DemandeFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly demandeService = inject(DemandeService);
  private readonly atelierService = inject(AtelierService);
  private readonly router = inject(Router);

  /** Rempli automatiquement depuis l'URL /demandes/:id/modifier. */
  @Input() id?: string;

  readonly listeVetements = Object.entries(LIBELLES_VETEMENT) as [TypeVetement, string][];
  readonly listeDegats = Object.entries(LIBELLES_DEGAT) as [TypeDegat, string][];
  readonly ateliers = signal<Atelier[]>([]);
  readonly envoi = signal(false);
  readonly erreur = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    nomClient: ['', [Validators.required, Validators.maxLength(100)]],
    emailClient: ['', [Validators.required, Validators.email]],
    typeVetement: ['' as TypeVetement | '', Validators.required],
    typeDegat: ['' as TypeDegat | '', Validators.required],
    description: ['', Validators.maxLength(1000)],
    atelierId: [null as number | null],
  });

  get modeEdition(): boolean {
    return !!this.id;
  }

  ngOnInit(): void {
    this.atelierService.lister().subscribe({ next: (a) => this.ateliers.set(a) });

    if (this.id) {
      this.demandeService.trouver(+this.id).subscribe({
        next: (d) =>
          this.form.patchValue({
            nomClient: d.nomClient,
            emailClient: d.emailClient,
            typeVetement: d.typeVetement,
            typeDegat: d.typeDegat,
            description: d.description ?? '',
            atelierId: d.atelier?.id ?? null,
          }),
        error: () => this.erreur.set('Demande introuvable'),
      });
    }
  }

  /** Affiche l'erreur d'un champ seulement après que l'utilisateur l'a touché. */
  invalide(champ: keyof typeof this.form.controls): boolean {
    const c = this.form.controls[champ];
    return c.invalid && (c.touched || c.dirty);
  }

  enregistrer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.envoi.set(true);
    this.erreur.set(null);

    const requete = this.form.getRawValue() as DemandeReparationRequest;
    const appel = this.id
      ? this.demandeService.modifier(+this.id, requete)
      : this.demandeService.creer(requete);

    appel.subscribe({
      next: () => this.router.navigate(['/']),
      error: (e) => {
        this.erreur.set(e.error?.message ?? "Erreur lors de l'enregistrement");
        this.envoi.set(false);
      },
    });
  }
}
