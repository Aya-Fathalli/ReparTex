package com.repartex.controller;

import com.repartex.dto.DemandeReparationRequest;
import com.repartex.dto.StatutRequest;
import com.repartex.model.DemandeReparation;
import com.repartex.model.Statut;
import com.repartex.service.DemandeReparationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints REST des demandes de réparation. */
@RestController
@RequestMapping("/api/demandes")
@Tag(name = "Demandes de réparation")
public class DemandeReparationController {

    private final DemandeReparationService service;

    public DemandeReparationController(DemandeReparationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les demandes (filtre optionnel par statut)")
    public List<DemandeReparation> lister(@RequestParam(required = false) Statut statut) {
        return service.lister(statut);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une demande")
    public DemandeReparation trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une demande (estimation calculée automatiquement)")
    public DemandeReparation creer(@Valid @RequestBody DemandeReparationRequest requete) {
        return service.creer(requete);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une demande (estimation recalculée)")
    public DemandeReparation modifier(@PathVariable Long id, @Valid @RequestBody DemandeReparationRequest requete) {
        return service.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une demande")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Changer le statut d'une demande")
    public DemandeReparation changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest requete) {
        return service.changerStatut(id, requete.statut());
    }
}
