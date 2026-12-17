package com.repartex.dto;

import com.repartex.model.TypeDegat;
import com.repartex.model.TypeVetement;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Données envoyées par le frontend pour créer ou modifier une demande.
 * Le prix, le délai et la difficulté ne sont pas envoyés : ils sont calculés
 * par le service Python. Le statut se change via PATCH /api/demandes/{id}/statut.
 */
public record DemandeReparationRequest(
        @NotBlank(message = "Le nom du client est obligatoire")
        @Size(max = 100)
        String nomClient,

        @NotBlank(message = "L'email du client est obligatoire")
        @Email(message = "Email invalide")
        @Size(max = 150)
        String emailClient,

        @NotNull(message = "Le type de vêtement est obligatoire")
        TypeVetement typeVetement,

        @NotNull(message = "Le type de dégât est obligatoire")
        TypeDegat typeDegat,

        @Size(max = 1000)
        String description,

        Long atelierId
) {
}
