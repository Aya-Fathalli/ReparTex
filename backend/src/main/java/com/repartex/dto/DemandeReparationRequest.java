package com.repartex.dto;

import com.repartex.model.TypeDegat;
import com.repartex.model.TypeVetement;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Données envoyées par le frontend pour créer ou modifier une demande.
 * - Pour un CLIENT, le nom et l'email sont pris dans son compte (les champs sont ignorés).
 * - Pour l'ADMIN, le nom et l'email du client sont obligatoires.
 * Le prix, le délai et la difficulté sont calculés par le service Python.
 */
public record DemandeReparationRequest(
        @Size(max = 100)
        String nomClient,

        @Email(message = "Email invalide")
        @Size(max = 150)
        String emailClient,

        @NotNull(message = "Le type de vêtement est obligatoire")
        TypeVetement typeVetement,

        @NotNull(message = "Le type de dégât est obligatoire")
        TypeDegat typeDegat,

        @Size(max = 1000)
        String description
) {
}
