package com.repartex.dto;

import com.repartex.model.TypeDegat;
import com.repartex.model.TypeVetement;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Demande d'estimation en direct (formulaire), sans rien enregistrer. */
public record EstimationRequest(
        @NotNull TypeVetement typeVetement,
        @NotNull TypeDegat typeDegat,
        @Size(max = 1000) String description
) {
}
