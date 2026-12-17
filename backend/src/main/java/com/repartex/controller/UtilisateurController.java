package com.repartex.controller;

import com.repartex.dto.AuthDtos.CreationUtilisateurRequest;
import com.repartex.dto.AuthDtos.UtilisateurDto;
import com.repartex.security.UtilisateurConnecte;
import com.repartex.service.UtilisateurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Gestion des comptes — réservée à l'administrateur. */
@RestController
@RequestMapping("/api/utilisateurs")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Utilisateurs (admin)")
public class UtilisateurController {

    private final UtilisateurService service;

    public UtilisateurController(UtilisateurService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les comptes")
    public List<UtilisateurDto> lister() {
        return service.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un compte (client, atelier ou admin)")
    public UtilisateurDto creer(@Valid @RequestBody CreationUtilisateurRequest requete) {
        return service.creer(requete);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un compte (et ses demandes)")
    public void supprimer(@PathVariable Long id, Authentication authentication) {
        service.supprimer(id, UtilisateurConnecte.depuis(authentication).id());
    }
}
