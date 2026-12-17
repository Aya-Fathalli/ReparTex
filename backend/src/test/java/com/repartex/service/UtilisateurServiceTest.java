package com.repartex.service;

import com.repartex.dto.AuthDtos.CreationUtilisateurRequest;
import com.repartex.exception.AccesRefuseException;
import com.repartex.exception.EmailDejaUtiliseException;
import com.repartex.model.Role;
import com.repartex.model.Utilisateur;
import com.repartex.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests de la gestion des comptes par l'admin. */
@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    @Mock
    private UtilisateurRepository repository;

    private UtilisateurService service() {
        return new UtilisateurService(repository, new BCryptPasswordEncoder(4));
    }

    @Test
    void creer_compteAtelier() {
        when(repository.existsByEmailIgnoreCase(any())).thenReturn(false);
        when(repository.save(any(Utilisateur.class))).thenAnswer(inv -> inv.getArgument(0));

        var cree = service().creer(new CreationUtilisateurRequest("Atelier 2", "a2@repartex.tn", "atelier1234", Role.ATELIER));

        assertThat(cree.role()).isEqualTo(Role.ATELIER);
    }

    @Test
    void creer_emailDejaPris_estRefuse() {
        when(repository.existsByEmailIgnoreCase("admin@repartex.tn")).thenReturn(true);

        assertThatThrownBy(() -> service().creer(
                new CreationUtilisateurRequest("X", "admin@repartex.tn", "secret123", Role.ADMIN)))
                .isInstanceOf(EmailDejaUtiliseException.class);
    }

    @Test
    void supprimer_sonPropreCompte_estRefuse() {
        assertThatThrownBy(() -> service().supprimer(1L, 1L)).isInstanceOf(AccesRefuseException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void supprimer_unAutreCompte_autorise() {
        Utilisateur client = new Utilisateur("C", "c@example.com", "x", Role.CLIENT);
        when(repository.findById(5L)).thenReturn(Optional.of(client));

        service().supprimer(5L, 1L);

        verify(repository).delete(client);
    }
}
