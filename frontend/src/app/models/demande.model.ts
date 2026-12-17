// Valeurs identiques aux enums Java et aux contraintes CHECK de la base
export type TypeVetement = 'TSHIRT' | 'PANTALON' | 'JEAN' | 'ROBE' | 'VESTE' | 'MANTEAU' | 'AUTRE';
export type TypeDegat = 'BOUTON' | 'OURLET' | 'COUTURE' | 'FERMETURE_ECLAIR' | 'TROU' | 'AJUSTEMENT';
export type Statut = 'DEPOSEE' | 'ACCEPTEE' | 'EN_COURS' | 'TERMINEE' | 'ANNULEE';

/** Demande telle que renvoyée par l'API. */
export interface DemandeReparation {
  id: number;
  nomClient: string;
  emailClient: string;
  typeVetement: TypeVetement;
  typeDegat: TypeDegat;
  description?: string;
  statut: Statut;
  prixEstime?: number | null;
  delaiEstimeJours?: number | null;
  scoreDifficulte?: number | null;
  dateDepot: string;
  clientId?: number | null;
}

/**
 * Données envoyées à l'API pour créer ou modifier une demande.
 * Le nom et l'email ne sont utilisés que par l'admin (pour un client, l'API prend son compte).
 */
export interface DemandeReparationRequest {
  nomClient?: string;
  emailClient?: string;
  typeVetement: TypeVetement;
  typeDegat: TypeDegat;
  description?: string;
}

/** Réponse de l'estimation en direct (POST /api/estimation). */
export interface Estimation {
  prixEstime: number;
  delaiEstimeJours: number;
  scoreDifficulte: number;
  explications: string[];
}

// Libellés affichés à l'écran
export const LIBELLES_VETEMENT: Record<TypeVetement, string> = {
  TSHIRT: 'T-shirt',
  PANTALON: 'Pantalon',
  JEAN: 'Jean',
  ROBE: 'Robe',
  VESTE: 'Veste',
  MANTEAU: 'Manteau',
  AUTRE: 'Autre',
};

export const LIBELLES_DEGAT: Record<TypeDegat, string> = {
  BOUTON: 'Bouton',
  OURLET: 'Ourlet',
  COUTURE: 'Couture',
  FERMETURE_ECLAIR: 'Fermeture éclair',
  TROU: 'Trou',
  AJUSTEMENT: 'Ajustement',
};

export const LIBELLES_STATUT: Record<Statut, string> = {
  DEPOSEE: 'Déposée',
  ACCEPTEE: 'Acceptée',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
  ANNULEE: 'Annulée',
};

/** Statuts suivants autorisés (même règle que Statut.java côté backend). */
export const TRANSITIONS: Record<Statut, Statut[]> = {
  DEPOSEE: ['ACCEPTEE', 'ANNULEE'],
  ACCEPTEE: ['EN_COURS', 'ANNULEE'],
  EN_COURS: ['TERMINEE'],
  TERMINEE: [],
  ANNULEE: [],
};
