package com.repartex.service;

import com.repartex.dto.AuthDtos.AuthResponse;
import com.repartex.dto.AuthDtos.InscriptionRequest;
import com.repartex.dto.AuthDtos.LoginRequest;
import com.repartex.dto.AuthDtos.UtilisateurDto;
import com.repartex.exception.EmailDejaUtiliseException;
import com.repartex.exception.IdentifiantsInvalidesException;
import com.repartex.model.Role;
import com.repartex.model.Utilisateur;
import com.repartex.repository.UtilisateurRepository;
import com.repartex.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Connexion et inscription. */
@Service
public class AuthService {

    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UtilisateurRepository repository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Vérifie l'email et le mot de passe, puis renvoie un jeton. */
    public AuthResponse connecter(LoginRequest requete) {
        Utilisateur utilisateur = repository.findByEmailIgnoreCase(requete.email().trim())
                .filter(u -> passwordEncoder.matches(requete.motDePasse(), u.getMotDePasse()))
                // Même message que l'email soit inconnu ou le mot de passe faux (sécurité)
                .orElseThrow(IdentifiantsInvalidesException::new);
        return reponse(utilisateur);
    }

    /** Crée un compte CLIENT et connecte directement le nouvel utilisateur. */
    public AuthResponse inscrire(InscriptionRequest requete) {
        String email = requete.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new EmailDejaUtiliseException(email);
        }
        Utilisateur utilisateur = new Utilisateur(
                requete.nom().trim(), email, passwordEncoder.encode(requete.motDePasse()), Role.CLIENT);
        return reponse(repository.save(utilisateur));
    }

    private AuthResponse reponse(Utilisateur utilisateur) {
        return new AuthResponse(jwtService.genererToken(utilisateur), UtilisateurDto.de(utilisateur));
    }
}
