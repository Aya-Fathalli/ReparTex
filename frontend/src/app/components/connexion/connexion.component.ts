import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../services/auth.service';

/** Page de connexion (avec raccourcis vers les comptes de démonstration). */
@Component({
  selector: 'app-connexion',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './connexion.component.html',
  styleUrl: '../../auth-pages.css',
})
export class ConnexionComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly envoi = signal(false);
  readonly erreur = signal<string | null>(null);

  readonly comptesDemo = [
    { libelle: 'Client', email: 'sarra@example.com', motDePasse: 'client1234' },
    { libelle: 'Atelier', email: 'atelier@repartex.tn', motDePasse: 'atelier1234' },
    { libelle: 'Admin', email: 'admin@repartex.tn', motDePasse: 'admin1234' },
  ];

  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', Validators.required],
  });

  remplir(compte: { email: string; motDePasse: string }): void {
    this.form.setValue({ email: compte.email, motDePasse: compte.motDePasse });
  }

  seConnecter(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.envoi.set(true);
    this.erreur.set(null);
    const { email, motDePasse } = this.form.getRawValue();
    this.auth.connecter(email, motDePasse).subscribe({
      next: () => this.router.navigate(['/demandes']),
      error: (e) => {
        this.erreur.set(e.status === 0 ? "Impossible de joindre l'API (backend lancé ?)" : e.error?.message ?? 'Connexion impossible');
        this.envoi.set(false);
      },
    });
  }
}
