package com.repartex.service;

import com.repartex.dto.AuthDtos.CreationUtilisateurRequest;
import com.repartex.dto.AuthDtos.UtilisateurDto;
import com.repartex.exception.AccesRefuseException;
import com.repartex.exception.EmailDejaUtiliseException;
import com.repartex.exception.ResourceNotFoundException;
import com.repartex.model.Utilisateur;
import com.repartex.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/** Gestion des comptes par l'administrateur. */
@Service
public class UtilisateurService {

    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UtilisateurDto> lister() {
        return repository.findAllByOrderByRoleAscNomAsc().stream().map(UtilisateurDto::de).toList();
    }

    public UtilisateurDto trouver(Long id) {
        return UtilisateurDto.de(charger(id));
    }

    public UtilisateurDto creer(CreationUtilisateurRequest requete) {
        String email = requete.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new EmailDejaUtiliseException(email);
        }
        Utilisateur utilisateur = new Utilisateur(
                requete.nom().trim(), email, passwordEncoder.encode(requete.motDePasse()), requete.role());
        return UtilisateurDto.de(repository.save(utilisateur));
    }

    /** Supprime un compte (et ses demandes). L'admin ne peut pas supprimer son propre compte. */
    public void supprimer(Long id, Long idAdminConnecte) {
        if (id.equals(idAdminConnecte)) {
            throw new AccesRefuseException("Vous ne pouvez pas supprimer votre propre compte");
        }
        repository.delete(charger(id));
    }

    private Utilisateur charger(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur " + id + " introuvable"));
    }
}
