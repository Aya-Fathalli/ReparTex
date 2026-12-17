package com.repartex.controller;

import com.repartex.dto.AuthDtos.AuthResponse;
import com.repartex.dto.AuthDtos.InscriptionRequest;
import com.repartex.dto.AuthDtos.LoginRequest;
import com.repartex.dto.AuthDtos.UtilisateurDto;
import com.repartex.security.UtilisateurConnecte;
import com.repartex.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Connexion, inscription et profil de l'utilisateur connecté. */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    @Operation(summary = "Se connecter (renvoie un jeton JWT)")
    public AuthResponse login(@Valid @RequestBody LoginRequest requete) {
        return service.connecter(requete);
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un compte client")
    public AuthResponse inscription(@Valid @RequestBody InscriptionRequest requete) {
        return service.inscrire(requete);
    }

    @GetMapping("/moi")
    @Operation(summary = "Utilisateur connecté")
    public UtilisateurDto moi(Authentication authentication) {
        UtilisateurConnecte moi = UtilisateurConnecte.depuis(authentication);
        return new UtilisateurDto(moi.id(), moi.nom(), moi.email(), moi.role());
    }
}
