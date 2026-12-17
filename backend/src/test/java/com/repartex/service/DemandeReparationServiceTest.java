package com.repartex.service;

import com.repartex.dto.DemandeReparationRequest;
import com.repartex.dto.EstimationResponse;
import com.repartex.exception.ResourceNotFoundException;
import com.repartex.exception.TransitionInvalideException;
import com.repartex.model.*;
import com.repartex.repository.DemandeReparationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests unitaires du service métier (sans base de données, grâce à Mockito). */
@ExtendWith(MockitoExtension.class)
class DemandeReparationServiceTest {

    @Mock
    private DemandeReparationRepository repository;
    @Mock
    private AtelierService atelierService;
    @Mock
    private EstimationClient estimationClient;

    @InjectMocks
    private DemandeReparationService service;

    private DemandeReparationRequest requete;

    @BeforeEach
    void setUp() {
        requete = new DemandeReparationRequest(
                "Sarra Ben Ali", "sarra@example.com",
                TypeVetement.JEAN, TypeDegat.FERMETURE_ECLAIR, "urgent", null);
        lenient().when(repository.save(any(DemandeReparation.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void creer_remplitLEstimationEtMetLeStatutDeposee() {
        when(estimationClient.estimer(any(), any(), any())).thenReturn(Optional.of(
                new EstimationResponse(new BigDecimal("18.0"), 2, 3, List.of())));

        DemandeReparation d = service.creer(requete);

        assertThat(d.getStatut()).isEqualTo(Statut.DEPOSEE);
        assertThat(d.getPrixEstime()).isEqualByComparingTo("18.0");
        assertThat(d.getDelaiEstimeJours()).isEqualTo(2);
        assertThat(d.getScoreDifficulte()).isEqualTo(3);
    }

    @Test
    void creer_fonctionneMemeSiLeServiceIAEstIndisponible() {
        when(estimationClient.estimer(any(), any(), any())).thenReturn(Optional.empty());

        DemandeReparation d = service.creer(requete);

        assertThat(d.getNomClient()).isEqualTo("Sarra Ben Ali");
        assertThat(d.getPrixEstime()).isNull();
        verify(repository).save(d);
    }

    @Test
    void trouver_idInexistant_leveUneException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.trouver(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void changerStatut_transitionAutorisee() {
        DemandeReparation d = new DemandeReparation();
        d.setStatut(Statut.DEPOSEE);
        when(repository.findById(1L)).thenReturn(Optional.of(d));

        assertThat(service.changerStatut(1L, Statut.ACCEPTEE).getStatut()).isEqualTo(Statut.ACCEPTEE);
    }

    @Test
    void changerStatut_transitionInterdite_leveUneException() {
        DemandeReparation d = new DemandeReparation();
        d.setStatut(Statut.TERMINEE);
        when(repository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.changerStatut(1L, Statut.DEPOSEE))
                .isInstanceOf(TransitionInvalideException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void supprimer_appelleLeRepository() {
        DemandeReparation d = new DemandeReparation();
        when(repository.findById(1L)).thenReturn(Optional.of(d));

        service.supprimer(1L);

        verify(repository).delete(d);
    }
}
