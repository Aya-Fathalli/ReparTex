package com.repartex.service;

import com.repartex.dto.DemandeReparationRequest;
import com.repartex.exception.ResourceNotFoundException;
import com.repartex.exception.TransitionInvalideException;
import com.repartex.model.DemandeReparation;
import com.repartex.model.Statut;
import com.repartex.repository.DemandeReparationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Logique métier des demandes de réparation. */
@Service
public class DemandeReparationService {

    private final DemandeReparationRepository repository;
    private final AtelierService atelierService;
    private final EstimationClient estimationClient;

    public DemandeReparationService(DemandeReparationRepository repository,
                                    AtelierService atelierService,
                                    EstimationClient estimationClient) {
        this.repository = repository;
        this.atelierService = atelierService;
        this.estimationClient = estimationClient;
    }

    /** Liste toutes les demandes, ou seulement celles d'un statut donné. */
    public List<DemandeReparation> lister(Statut statut) {
        return statut == null
                ? repository.findAllByOrderByDateDepotDesc()
                : repository.findByStatutOrderByDateDepotDesc(statut);
    }

    public DemandeReparation trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande " + id + " introuvable"));
    }

    public DemandeReparation creer(DemandeReparationRequest requete) {
        DemandeReparation demande = new DemandeReparation();
        appliquer(demande, requete);
        demande.setStatut(Statut.DEPOSEE);
        return repository.save(demande);
    }

    public DemandeReparation modifier(Long id, DemandeReparationRequest requete) {
        DemandeReparation demande = trouver(id);
        appliquer(demande, requete);
        return repository.save(demande);
    }

    public void supprimer(Long id) {
        repository.delete(trouver(id));
    }

    /** Change le statut en respectant le cycle de vie (voir Statut.peutPasserA). */
    public DemandeReparation changerStatut(Long id, Statut nouveau) {
        DemandeReparation demande = trouver(id);
        if (!demande.getStatut().peutPasserA(nouveau)) {
            throw new TransitionInvalideException(
                    "Passage de " + demande.getStatut() + " à " + nouveau + " non autorisé");
        }
        demande.setStatut(nouveau);
        return repository.save(demande);
    }

    /** Copie les données de la requête dans l'entité et recalcule l'estimation. */
    private void appliquer(DemandeReparation demande, DemandeReparationRequest requete) {
        demande.setNomClient(requete.nomClient());
        demande.setEmailClient(requete.emailClient());
        demande.setTypeVetement(requete.typeVetement());
        demande.setTypeDegat(requete.typeDegat());
        demande.setDescription(requete.description());
        demande.setAtelier(requete.atelierId() == null ? null : atelierService.trouver(requete.atelierId()));

        estimationClient.estimer(requete.typeVetement(), requete.typeDegat(), requete.description())
                .ifPresent(estimation -> {
                    demande.setPrixEstime(estimation.prixEstime());
                    demande.setDelaiEstimeJours(estimation.delaiEstimeJours());
                    demande.setScoreDifficulte(estimation.scoreDifficulte());
                });
    }
}
