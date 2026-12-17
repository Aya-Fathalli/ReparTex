package com.repartex.service;

import com.repartex.dto.DemandeReparationRequest;
import com.repartex.dto.EstimationResponse;
import com.repartex.exception.AccesRefuseException;
import com.repartex.exception.ResourceNotFoundException;
import com.repartex.exception.TransitionInvalideException;
import com.repartex.model.*;
import com.repartex.repository.DemandeReparationRepository;
import com.repartex.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static com.repartex.TestUtilisateurs.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests unitaires du service métier et des droits de chaque profil (sans base de données). */
@ExtendWith(MockitoExtension.class)
class DemandeReparationServiceTest {

    @Mock
    private DemandeReparationRepository repository;
    @Mock
    private UtilisateurRepository utilisateurRepository;
    @Mock
    private EstimationClient estimationClient;

    @InjectMocks
    private DemandeReparationService service;

    private final DemandeReparationRequest requete = new DemandeReparationRequest(
            null, null, TypeVetement.JEAN, TypeDegat.FERMETURE_ECLAIR, "urgent");

    @BeforeEach
    void setUp() {
        lenient().when(repository.save(any(DemandeReparation.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    /** Demande appartenant à Sarra, avec le statut donné. */
    private DemandeReparation demandeDeSarra(Statut statut) {
        Utilisateur sarra = new Utilisateur("Sarra Ben Ali", "sarra@example.com", "x", Role.CLIENT);
        sarra.setId(SARRA.id());
        DemandeReparation d = new DemandeReparation();
        d.setId(10L);
        d.setClient(sarra);
        d.setStatut(statut);
        when(repository.findById(10L)).thenReturn(Optional.of(d));
        return d;
    }

    // ---------- Liste ----------

    @Test
    void lister_client_neVoitQueSesDemandes() {
        service.lister(null, SARRA);
        verify(repository).findByClient_IdOrderByDateDepotDesc(SARRA.id());
        verify(repository, never()).findAllByOrderByDateDepotDesc();
    }

    @Test
    void lister_atelier_voitToutesLesDemandes() {
        service.lister(Statut.DEPOSEE, ATELIER);
        verify(repository).findByStatutOrderByDateDepotDesc(Statut.DEPOSEE);
    }

    @Test
    void trouver_client_demandeDUnAutre_renvoieIntrouvable() {
        demandeDeSarra(Statut.DEPOSEE);
        assertThatThrownBy(() -> service.trouver(10L, YOUSSEF)).isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------- Création ----------

    @Test
    void creer_client_utiliseSonCompteEtRemplitLEstimation() {
        when(utilisateurRepository.getReferenceById(SARRA.id())).thenReturn(new Utilisateur());
        when(estimationClient.estimer(any(), any(), any())).thenReturn(Optional.of(
                new EstimationResponse(new BigDecimal("18.0"), 2, 3, List.of())));

        DemandeReparation d = service.creer(requete, SARRA);

        assertThat(d.getNomClient()).isEqualTo("Sarra Ben Ali");
        assertThat(d.getEmailClient()).isEqualTo("sarra@example.com");
        assertThat(d.getStatut()).isEqualTo(Statut.DEPOSEE);
        assertThat(d.getPrixEstime()).isEqualByComparingTo("18.0");
    }

    @Test
    void creer_fonctionneMemeSiLeServiceIAEstIndisponible() {
        when(utilisateurRepository.getReferenceById(SARRA.id())).thenReturn(new Utilisateur());
        when(estimationClient.estimer(any(), any(), any())).thenReturn(Optional.empty());

        DemandeReparation d = service.creer(requete, SARRA);

        assertThat(d.getPrixEstime()).isNull();
        verify(repository).save(d);
    }

    @Test
    void creer_atelier_estRefuse() {
        assertThatThrownBy(() -> service.creer(requete, ATELIER)).isInstanceOf(AccesRefuseException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void creer_admin_sansCoordonneesDuClient_estRefuse() {
        assertThatThrownBy(() -> service.creer(requete, ADMIN)).isInstanceOf(IllegalArgumentException.class);
    }

    // ---------- Modification / suppression ----------

    @Test
    void modifier_client_demandeDejaAcceptee_estRefuse() {
        demandeDeSarra(Statut.ACCEPTEE);
        assertThatThrownBy(() -> service.modifier(10L, requete, SARRA)).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void supprimer_client_demandeDeposee_autorise() {
        DemandeReparation d = demandeDeSarra(Statut.DEPOSEE);
        service.supprimer(10L, SARRA);
        verify(repository).delete(d);
    }

    @Test
    void supprimer_atelier_estRefuse() {
        demandeDeSarra(Statut.DEPOSEE);
        assertThatThrownBy(() -> service.supprimer(10L, ATELIER)).isInstanceOf(AccesRefuseException.class);
    }

    // ---------- Statuts ----------

    @Test
    void changerStatut_atelier_transitionAutorisee() {
        demandeDeSarra(Statut.DEPOSEE);
        assertThat(service.changerStatut(10L, Statut.ACCEPTEE, ATELIER).getStatut()).isEqualTo(Statut.ACCEPTEE);
    }

    @Test
    void changerStatut_transitionInterdite_leveUneException() {
        demandeDeSarra(Statut.TERMINEE);
        assertThatThrownBy(() -> service.changerStatut(10L, Statut.DEPOSEE, ADMIN))
                .isInstanceOf(TransitionInvalideException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void changerStatut_client_peutAnnulerUneDemandeAcceptee() {
        demandeDeSarra(Statut.ACCEPTEE);
        assertThat(service.changerStatut(10L, Statut.ANNULEE, SARRA).getStatut()).isEqualTo(Statut.ANNULEE);
    }

    @Test
    void changerStatut_client_nePeutPasFaireAvancerLaReparation() {
        demandeDeSarra(Statut.ACCEPTEE);
        assertThatThrownBy(() -> service.changerStatut(10L, Statut.EN_COURS, SARRA))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void changerStatut_client_nePeutPlusAnnulerUneDemandeEnCours() {
        demandeDeSarra(Statut.EN_COURS);
        assertThatThrownBy(() -> service.changerStatut(10L, Statut.ANNULEE, SARRA))
                .isInstanceOf(AccesRefuseException.class);
    }
}
