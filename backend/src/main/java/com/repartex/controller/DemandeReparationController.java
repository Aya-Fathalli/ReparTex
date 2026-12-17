package com.repartex.controller;

import com.repartex.dto.DemandeReparationRequest;
import com.repartex.dto.StatutRequest;
import com.repartex.model.DemandeReparation;
import com.repartex.model.Statut;
import com.repartex.security.UtilisateurConnecte;
import com.repartex.service.DemandeReparationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST des demandes de réparation.
 * Les droits dépendent du profil connecté (voir DemandeReparationService).
 */
@RestController
@RequestMapping("/api/demandes")
@Tag(name = "Demandes de réparation")
public class DemandeReparationController {

    private final DemandeReparationService service;

    public DemandeReparationController(DemandeReparationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les demandes visibles (client : les siennes ; atelier/admin : toutes)")
    public List<DemandeReparation> lister(@RequestParam(required = false) Statut statut, Authentication auth) {
        return service.lister(statut, UtilisateurConnecte.depuis(auth));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une demande")
    public DemandeReparation trouver(@PathVariable Long id, Authentication auth) {
        return service.trouver(id, UtilisateurConnecte.depuis(auth));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une demande (client ou admin ; estimation calculée automatiquement)")
    public DemandeReparation creer(@Valid @RequestBody DemandeReparationRequest requete, Authentication auth) {
        return service.creer(requete, UtilisateurConnecte.depuis(auth));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une demande (client : tant qu'elle est déposée ; admin : toujours)")
    public DemandeReparation modifier(@PathVariable Long id, @Valid @RequestBody DemandeReparationRequest requete,
                                      Authentication auth) {
        return service.modifier(id, requete, UtilisateurConnecte.depuis(auth));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une demande (client : tant qu'elle est déposée ; admin : toujours)")
    public void supprimer(@PathVariable Long id, Authentication auth) {
        service.supprimer(id, UtilisateurConnecte.depuis(auth));
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Changer le statut (atelier/admin ; le client peut seulement annuler)")
    public DemandeReparation changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest requete,
                                           Authentication auth) {
        return service.changerStatut(id, requete.statut(), UtilisateurConnecte.depuis(auth));
    }
}
