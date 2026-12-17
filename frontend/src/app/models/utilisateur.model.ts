export type Role = 'CLIENT' | 'ATELIER' | 'ADMIN';

export interface Utilisateur {
  id: number;
  nom: string;
  email: string;
  role: Role;
}

/** Réponse de POST /api/auth/login et /api/auth/inscription. */
export interface AuthResponse {
  token: string;
  utilisateur: Utilisateur;
}

export interface CreationUtilisateur {
  nom: string;
  email: string;
  motDePasse: string;
  role: Role;
}

export const LIBELLES_ROLE: Record<Role, string> = {
  CLIENT: 'Client',
  ATELIER: 'Atelier',
  ADMIN: 'Administrateur',
};
