package com.repartex.service;

import com.repartex.dto.DemandeReparationRequest;
import com.repartex.exception.AccesRefuseException;
import com.repartex.exception.ResourceNotFoundException;
import com.repartex.exception.TransitionInvalideException;
import com.repartex.model.DemandeReparation;
import com.repartex.model.Statut;
import com.repartex.repository.DemandeReparationRepository;
import com.repartex.repository.UtilisateurRepository;
import com.repartex.security.UtilisateurConnecte;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

/**
 * Logique métier des demandes de réparation, avec les règles de chaque profil :
 * - CLIENT  : ne voit que ses demandes ; modifie/supprime tant qu'elle est DEPOSEE ;
 *             peut l'annuler tant qu'elle n'est pas EN_COURS.
 * - ATELIER : voit toutes les demandes et fait avancer leur statut.
 * - ADMIN   : tous les droits.
 */
@Service
public class DemandeReparationService {

    private static final Set<Statut> ANNULABLES_PAR_CLIENT = Set.of(Statut.DEPOSEE, Statut.ACCEPTEE);

    private final DemandeReparationRepository repository;
    private final UtilisateurRepository utilisateurRepository;
    private final EstimationClient estimationClient;

    public DemandeReparationService(DemandeReparationRepository repository,
                                    UtilisateurRepository utilisateurRepository,
                                    EstimationClient estimationClient) {
        this.repository = repository;
        this.utilisateurRepository = utilisateurRepository;
        this.estimationClient = estimationClient;
    }

    /** Liste les demandes visibles par l'utilisateur, avec un filtre optionnel par statut. */
    public List<DemandeReparation> lister(Statut statut, UtilisateurConnecte moi) {
        if (moi.estClient()) {
            return statut == null
                    ? repository.findByClient_IdOrderByDateDepotDesc(moi.id())
                    : repository.findByClient_IdAndStatutOrderByDateDepotDesc(moi.id(), statut);
        }
        return statut == null
                ? repository.findAllByOrderByDateDepotDesc()
                : repository.findByStatutOrderByDateDepotDesc(statut);
    }

    public DemandeReparation trouver(Long id, UtilisateurConnecte moi) {
        DemandeReparation demande = charger(id);
        if (moi.estClient() && !demande.appartientA(moi.id())) {
            // On répond "introuvable" pour ne pas révéler l'existence des demandes des autres
            throw new ResourceNotFoundException("Demande " + id + " introuvable");
        }
        return demande;
    }

    public DemandeReparation creer(DemandeReparationRequest requete, UtilisateurConnecte moi) {
        if (moi.estAtelier()) {
            throw new AccesRefuseException("L'atelier ne crée pas de demandes");
        }
        DemandeReparation demande = new DemandeReparation();
        if (moi.estClient()) {
            demande.setClient(utilisateurRepository.getReferenceById(moi.id()));
            demande.setNomClient(moi.nom());
            demande.setEmailClient(moi.email());
        } else {
            exigerCoordonnees(requete);
            demande.setNomClient(requete.nomClient().trim());
            demande.setEmailClient(requete.emailClient().trim());
        }
        appliquer(demande, requete);
        demande.setStatut(Statut.DEPOSEE);
        return repository.save(demande);
    }

    public DemandeReparation modifier(Long id, DemandeReparationRequest requete, UtilisateurConnecte moi) {
        DemandeReparation demande = trouver(id, moi);
        if (moi.estAtelier()) {
            throw new AccesRefuseException("L'atelier ne modifie pas le contenu des demandes");
        }
        if (moi.estClient()) {
            exigerDeposee(demande, "modifiée");
        } else {
            exigerCoordonnees(requete);
            demande.setNomClient(requete.nomClient().trim());
            demande.setEmailClient(requete.emailClient().trim());
        }
        appliquer(demande, requete);
        return repository.save(demande);
    }

    public void supprimer(Long id, UtilisateurConnecte moi) {
        DemandeReparation demande = trouver(id, moi);
        if (moi.estAtelier()) {
            throw new AccesRefuseException("L'atelier ne supprime pas de demandes");
        }
        if (moi.estClient()) {
            exigerDeposee(demande, "supprimée");
        }
        repository.delete(demande);
    }

    /** Change le statut en respectant le cycle de vie (voir Statut.peutPasserA) et le profil. */
    public DemandeReparation changerStatut(Long id, Statut nouveau, UtilisateurConnecte moi) {
        DemandeReparation demande = trouver(id, moi);
        if (moi.estClient()) {
            boolean annulationAutorisee = nouveau == Statut.ANNULEE
                    && ANNULABLES_PAR_CLIENT.contains(demande.getStatut());
            if (!annulationAutorisee) {
                throw new AccesRefuseException("Un client peut seulement annuler une demande pas encore en cours");
            }
        }
        if (!demande.getStatut().peutPasserA(nouveau)) {
            throw new TransitionInvalideException(
                    "Passage de " + demande.getStatut() + " à " + nouveau + " non autorisé");
        }
        demande.setStatut(nouveau);
        return repository.save(demande);
    }

    private DemandeReparation charger(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande " + id + " introuvable"));
    }

    private void exigerDeposee(DemandeReparation demande, String action) {
        if (demande.getStatut() != Statut.DEPOSEE) {
            throw new AccesRefuseException(
                    "Une demande ne peut plus être " + action + " une fois prise en charge par l'atelier");
        }
    }

    private void exigerCoordonnees(DemandeReparationRequest requete) {
        if (!StringUtils.hasText(requete.nomClient()) || !StringUtils.hasText(requete.emailClient())) {
            throw new IllegalArgumentException("Le nom et l'email du client sont obligatoires");
        }
    }

    /** Copie les données de la requête dans l'entité et recalcule l'estimation. */
    private void appliquer(DemandeReparation demande, DemandeReparationRequest requete) {
        demande.setTypeVetement(requete.typeVetement());
        demande.setTypeDegat(requete.typeDegat());
        demande.setDescription(requete.description());

        estimationClient.estimer(requete.typeVetement(), requete.typeDegat(), requete.description())
                .ifPresent(estimation -> {
                    demande.setPrixEstime(estimation.prixEstime());
                    demande.setDelaiEstimeJours(estimation.delaiEstimeJours());
                    demande.setScoreDifficulte(estimation.scoreDifficulte());
                });
    }
}
