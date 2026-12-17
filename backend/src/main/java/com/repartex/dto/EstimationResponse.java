package com.repartex.dto;

import java.math.BigDecimal;
import java.util.List;

/** Réponse du service Python d'estimation (POST /estimer). */
public record EstimationResponse(
        BigDecimal prixEstime,
        Integer delaiEstimeJours,
        Integer scoreDifficulte,
        List<String> explications
) {
}
