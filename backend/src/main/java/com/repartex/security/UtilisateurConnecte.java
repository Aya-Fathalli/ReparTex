package com.repartex.security;

import com.repartex.model.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * L'utilisateur qui fait la requête, lu dans son jeton JWT.
 * Évite d'aller chercher l'utilisateur en base à chaque requête.
 */
public record UtilisateurConnecte(Long id, String nom, String email, Role role) {

    public static UtilisateurConnecte depuis(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        return new UtilisateurConnecte(
                Long.valueOf(jwt.getSubject()),
                jwt.getClaimAsString("nom"),
                jwt.getClaimAsString("email"),
                Role.valueOf(jwt.getClaimAsString("role")));
    }

    public boolean estClient() { return role == Role.CLIENT; }
    public boolean estAtelier() { return role == Role.ATELIER; }
    public boolean estAdmin() { return role == Role.ADMIN; }
}
