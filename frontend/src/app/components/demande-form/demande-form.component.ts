import { DecimalPipe } from '@angular/common';
import { Component, DestroyRef, Input, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { catchError, debounceTime, of, switchMap } from 'rxjs';

import {
  DemandeReparationRequest,
  Estimation,
  LIBELLES_DEGAT,
  LIBELLES_VETEMENT,
  TypeDegat,
  TypeVetement,
} from '../../models/demande.model';
import { AuthService } from '../../services/auth.service';
import { DemandeService } from '../../services/demande.service';

/**
 * Formulaire de création et de modification d'une demande.
 * - CLIENT : le nom et l'email viennent de son compte (pas de saisie).
 * - ADMIN  : saisit le nom et l'email du client (client sans compte, au comptoir).
 * L'estimation est recalculée en direct à chaque changement.
 */
@Component({
  selector: 'app-demande-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, DecimalPipe],
  templateUrl: './demande-form.component.html',
  styleUrl: './demande-form.component.css',
})
export class DemandeFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly demandeService = inject(DemandeService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  readonly auth = inject(AuthService);

  /** Rempli automatiquement depuis l'URL /demandes/:id/modifier. */
  @Input() id?: string;

  readonly listeVetements = Object.entries(LIBELLES_VETEMENT) as [TypeVetement, string][];
  readonly listeDegats = Object.entries(LIBELLES_DEGAT) as [TypeDegat, string][];
  readonly envoi = signal(false);
  readonly erreur = signal<string | null>(null);
  readonly estimation = signal<Estimation | null>(null);
  readonly calcul = signal(false);
  readonly estAdmin = this.auth.role() === 'ADMIN';

  readonly form = this.fb.nonNullable.group({
    nomClient: ['', this.estAdmin ? [Validators.required, Validators.maxLength(100)] : []],
    emailClient: ['', this.estAdmin ? [Validators.required, Validators.email] : []],
    typeVetement: ['' as TypeVetement | '', Validators.required],
    typeDegat: ['' as TypeDegat | '', Validators.required],
    description: ['', Validators.maxLength(1000)],
  });

  get modeEdition(): boolean {
    return !!this.id;
  }

  ngOnInit(): void {
    this.suivreEstimation();

    if (this.id) {
      this.demandeService.trouver(+this.id).subscribe({
        next: (d) =>
          this.form.patchValue({
            nomClient: d.nomClient,
            emailClient: d.emailClient,
            typeVetement: d.typeVetement,
            typeDegat: d.typeDegat,
            description: d.description ?? '',
          }),
        error: () => this.erreur.set('Demande introuvable'),
      });
    }
  }

  /** Recalcule l'estimation 400 ms après la dernière modification du vêtement, du dégât ou de la description. */
  private suivreEstimation(): void {
    this.form.valueChanges
      .pipe(
        debounceTime(400),
        switchMap((v) => {
          if (!v.typeVetement || !v.typeDegat) return of(null);
          this.calcul.set(true);
          return this.demandeService
            .estimer(v.typeVetement as TypeVetement, v.typeDegat as TypeDegat, v.description ?? '')
            .pipe(catchError(() => of(null)));
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((e) => {
        this.estimation.set(e);
        this.calcul.set(false);
      });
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
      next: () => this.router.navigate(['/demandes']),
      error: (e) => {
        this.erreur.set(e.error?.message ?? "Erreur lors de l'enregistrement");
        this.envoi.set(false);
      },
    });
  }
}
