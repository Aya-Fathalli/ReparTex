package com.repartex.dto;

import com.repartex.model.Role;
import com.repartex.model.Utilisateur;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Objets échangés pour la connexion, l'inscription et la gestion des comptes. */
public final class AuthDtos {

    private AuthDtos() {
    }

    /** POST /api/auth/login */
    public record LoginRequest(
            @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") String email,
            @NotBlank(message = "Le mot de passe est obligatoire") String motDePasse
    ) {
    }

    /** POST /api/auth/inscription (crée toujours un compte CLIENT) */
    public record InscriptionRequest(
            @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
            @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") @Size(max = 150) String email,
            @NotBlank(message = "Le mot de passe est obligatoire")
            @Size(min = 6, max = 72, message = "Le mot de passe doit contenir au moins 6 caractères") String motDePasse
    ) {
    }

    /** POST /api/utilisateurs (admin : crée un compte avec le rôle choisi) */
    public record CreationUtilisateurRequest(
            @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
            @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") @Size(max = 150) String email,
            @NotBlank(message = "Le mot de passe est obligatoire")
            @Size(min = 6, max = 72, message = "Le mot de passe doit contenir au moins 6 caractères") String motDePasse,
            @NotNull(message = "Le rôle est obligatoire") Role role
    ) {
    }

    /** Informations publiques d'un utilisateur (sans mot de passe). */
    public record UtilisateurDto(Long id, String nom, String email, Role role) {
        public static UtilisateurDto de(Utilisateur u) {
            return new UtilisateurDto(u.getId(), u.getNom(), u.getEmail(), u.getRole());
        }
    }

    /** Réponse de connexion / inscription : le jeton JWT et l'utilisateur connecté. */
    public record AuthResponse(String token, UtilisateurDto utilisateur) {
    }
}
