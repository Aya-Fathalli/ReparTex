package com.repartex.service;

import com.repartex.exception.ResourceNotFoundException;
import com.repartex.model.Atelier;
import com.repartex.repository.AtelierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests unitaires du service des ateliers. */
@ExtendWith(MockitoExtension.class)
class AtelierServiceTest {

    @Mock
    private AtelierRepository repository;

    @InjectMocks
    private AtelierService service;

    @Test
    void lister_renvoieTousLesAteliers() {
        when(repository.findAll()).thenReturn(List.of(new Atelier("A", "Tunis", null, null)));

        assertThat(service.lister()).hasSize(1);
    }

    @Test
    void creer_ignoreLIdEnvoyeParLeClient() {
        Atelier atelier = new Atelier("Atelier test", "Sfax", null, null);
        atelier.setId(42L);
        when(repository.save(any(Atelier.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.creer(atelier).getId()).isNull();
    }

    @Test
    void modifier_metAJourLesChamps() {
        Atelier existant = new Atelier("Ancien", "Tunis", null, null);
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(any(Atelier.class))).thenAnswer(inv -> inv.getArgument(0));

        Atelier resultat = service.modifier(1L, new Atelier("Nouveau", "Sousse", "71 000 000", "a@b.tn"));

        assertThat(resultat.getNom()).isEqualTo("Nouveau");
        assertThat(resultat.getVille()).isEqualTo("Sousse");
    }

    @Test
    void supprimer_idInexistant_leveUneException() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.supprimer(9L)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}
