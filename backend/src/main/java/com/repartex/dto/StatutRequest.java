package com.repartex.dto;

import com.repartex.model.Statut;
import jakarta.validation.constraints.NotNull;

/** Corps de la requête PATCH /api/demandes/{id}/statut. Exemple : {"statut": "ACCEPTEE"} */
public record StatutRequest(
        @NotNull(message = "Le statut est obligatoire")
        Statut statut
) {
}
