package com.repartex.service;

import com.repartex.exception.ResourceNotFoundException;
import com.repartex.model.Atelier;
import com.repartex.repository.AtelierRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Logique métier des ateliers. */
@Service
public class AtelierService {

    private final AtelierRepository repository;

    public AtelierService(AtelierRepository repository) {
        this.repository = repository;
    }

    public List<Atelier> lister() {
        return repository.findAll();
    }

    public Atelier trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Atelier " + id + " introuvable"));
    }

    public Atelier creer(Atelier atelier) {
        atelier.setId(null);
        return repository.save(atelier);
    }

    public Atelier modifier(Long id, Atelier donnees) {
        Atelier atelier = trouver(id);
        atelier.setNom(donnees.getNom());
        atelier.setVille(donnees.getVille());
        atelier.setTelephone(donnees.getTelephone());
        atelier.setEmail(donnees.getEmail());
        return repository.save(atelier);
    }

    public void supprimer(Long id) {
        // Les demandes liées redeviennent "non attribuées" (ON DELETE SET NULL en base)
        repository.delete(trouver(id));
    }
}
