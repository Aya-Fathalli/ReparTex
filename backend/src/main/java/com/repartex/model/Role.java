package com.repartex.model;

/**
 * Profils de l'application.
 * CLIENT  : dépose et suit ses propres demandes.
 * ATELIER : l'atelier (unique) qui réalise les réparations et fait avancer les statuts.
 * ADMIN   : voit et modifie tout, gère les utilisateurs.
 */
public enum Role {
    CLIENT, ATELIER, ADMIN
}
