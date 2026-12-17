import { Component, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../services/auth.service';

/** Vérifie que les deux mots de passe saisis sont identiques. */
function motsDePasseIdentiques(groupe: AbstractControl): ValidationErrors | null {
  const mdp = groupe.get('motDePasse')?.value;
  const confirmation = groupe.get('confirmation')?.value;
  return mdp && confirmation && mdp !== confirmation ? { differents: true } : null;
}

/** Formulaire d'inscription d'un client. */
@Component({
  selector: 'app-inscription',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './inscription.component.html',
  styleUrl: '../../auth-pages.css',
})
export class InscriptionComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly envoi = signal(false);
  readonly erreur = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group(
    {
      nom: ['', [Validators.required, Validators.maxLength(100)]],
      email: ['', [Validators.required, Validators.email]],
      motDePasse: ['', [Validators.required, Validators.minLength(6)]],
      confirmation: ['', Validators.required],
    },
    { validators: motsDePasseIdentiques },
  );

  invalide(champ: 'nom' | 'email' | 'motDePasse' | 'confirmation'): boolean {
    const c = this.form.controls[champ];
    return c.invalid && (c.touched || c.dirty);
  }

  sInscrire(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.envoi.set(true);
    this.erreur.set(null);
    const { nom, email, motDePasse } = this.form.getRawValue();
    this.auth.inscrire(nom, email, motDePasse).subscribe({
      next: () => this.router.navigate(['/demandes']),
      error: (e) => {
        this.erreur.set(e.error?.message ?? 'Inscription impossible');
        this.envoi.set(false);
      },
    });
  }
}
