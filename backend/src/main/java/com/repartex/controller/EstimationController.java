package com.repartex.controller;

import com.repartex.dto.EstimationRequest;
import com.repartex.dto.EstimationResponse;
import com.repartex.service.EstimationClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Estimation en direct pour le formulaire : le frontend affiche le prix
 * pendant la saisie, avant même d'enregistrer la demande.
 */
@RestController
@RequestMapping("/api/estimation")
@Tag(name = "Estimation")
public class EstimationController {

    private final EstimationClient client;

    public EstimationController(EstimationClient client) {
        this.client = client;
    }

    @PostMapping
    @Operation(summary = "Estimer une réparation sans l'enregistrer (204 si le service IA est indisponible)")
    public ResponseEntity<EstimationResponse> estimer(@Valid @RequestBody EstimationRequest requete) {
        return client.estimer(requete.typeVetement(), requete.typeDegat(), requete.description())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }
}
