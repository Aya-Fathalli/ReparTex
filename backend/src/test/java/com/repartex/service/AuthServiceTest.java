package com.repartex.service;

import com.repartex.dto.AuthDtos.AuthResponse;
import com.repartex.dto.AuthDtos.InscriptionRequest;
import com.repartex.dto.AuthDtos.LoginRequest;
import com.repartex.exception.EmailDejaUtiliseException;
import com.repartex.exception.IdentifiantsInvalidesException;
import com.repartex.model.Role;
import com.repartex.model.Utilisateur;
import com.repartex.repository.UtilisateurRepository;
import com.repartex.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests de la connexion et de l'inscription. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UtilisateurRepository repository;
    @Mock
    private JwtService jwtService;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4); // rapide pour les tests
    private AuthService service;
    private Utilisateur sarra;

    @BeforeEach
    void setUp() {
        service = new AuthService(repository, encoder, jwtService);
        sarra = new Utilisateur("Sarra", "sarra@example.com", encoder.encode("client1234"), Role.CLIENT);
        sarra.setId(3L);
        lenient().when(jwtService.genererToken(any())).thenReturn("jeton-test");
    }

    @Test
    void connecter_bonsIdentifiants_renvoieUnJeton() {
        when(repository.findByEmailIgnoreCase("sarra@example.com")).thenReturn(Optional.of(sarra));

        AuthResponse r = service.connecter(new LoginRequest("sarra@example.com", "client1234"));

        assertThat(r.token()).isEqualTo("jeton-test");
        assertThat(r.utilisateur().role()).isEqualTo(Role.CLIENT);
    }

    @Test
    void connecter_mauvaisMotDePasse_estRefuse() {
        when(repository.findByEmailIgnoreCase("sarra@example.com")).thenReturn(Optional.of(sarra));

        assertThatThrownBy(() -> service.connecter(new LoginRequest("sarra@example.com", "faux")))
                .isInstanceOf(IdentifiantsInvalidesException.class);
    }

    @Test
    void connecter_emailInconnu_estRefuse() {
        when(repository.findByEmailIgnoreCase(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.connecter(new LoginRequest("inconnu@example.com", "x")))
                .isInstanceOf(IdentifiantsInvalidesException.class);
    }

    @Test
    void inscrire_creeUnClientAvecMotDePasseHache() {
        when(repository.existsByEmailIgnoreCase("aya@example.com")).thenReturn(false);
        when(repository.save(any(Utilisateur.class))).thenAnswer(inv -> inv.getArgument(0));

        service.inscrire(new InscriptionRequest("Aya", "Aya@Example.com", "secret123"));

        ArgumentCaptor<Utilisateur> capture = ArgumentCaptor.forClass(Utilisateur.class);
        verify(repository).save(capture.capture());
        Utilisateur cree = capture.getValue();
        assertThat(cree.getRole()).isEqualTo(Role.CLIENT);
        assertThat(cree.getEmail()).isEqualTo("aya@example.com");
        assertThat(cree.getMotDePasse()).isNotEqualTo("secret123");
        assertThat(encoder.matches("secret123", cree.getMotDePasse())).isTrue();
    }

    @Test
    void inscrire_emailDejaUtilise_estRefuse() {
        when(repository.existsByEmailIgnoreCase("sarra@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.inscrire(new InscriptionRequest("Sarra", "sarra@example.com", "secret123")))
                .isInstanceOf(EmailDejaUtiliseException.class);
        verify(repository, never()).save(any());
    }
}
