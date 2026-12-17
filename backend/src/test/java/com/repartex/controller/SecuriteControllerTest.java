package com.repartex.controller;

import com.repartex.dto.AuthDtos.AuthResponse;
import com.repartex.dto.AuthDtos.LoginRequest;
import com.repartex.dto.AuthDtos.UtilisateurDto;
import com.repartex.exception.IdentifiantsInvalidesException;
import com.repartex.model.Role;
import com.repartex.security.SecurityConfig;
import com.repartex.service.AuthService;
import com.repartex.service.UtilisateurService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static com.repartex.TestUtilisateurs.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Connexion et accès réservés à l'admin. */
@WebMvcTest({AuthController.class, UtilisateurController.class})
@Import(SecurityConfig.class)
class SecuriteControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private AuthService authService;
    @MockBean
    private UtilisateurService utilisateurService;

    @Test
    void login_estAccessibleSansJeton() throws Exception {
        when(authService.connecter(any(LoginRequest.class))).thenReturn(new AuthResponse("jeton",
                new UtilisateurDto(3L, "Sarra", "sarra@example.com", Role.CLIENT)));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"sarra@example.com\",\"motDePasse\":\"client1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jeton"))
                .andExpect(jsonPath("$.utilisateur.role").value("CLIENT"));
    }

    @Test
    void login_mauvaisIdentifiants_renvoie401() throws Exception {
        when(authService.connecter(any())).thenThrow(new IdentifiantsInvalidesException());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"sarra@example.com\",\"motDePasse\":\"faux\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect"));
    }

    @Test
    void inscription_motDePasseTropCourt_renvoie400() throws Exception {
        mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Aya\",\"email\":\"aya@example.com\",\"motDePasse\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.motDePasse").exists());
    }

    @Test
    void moi_renvoieLeProfilDuJeton() throws Exception {
        mvc.perform(get("/api/auth/moi").with(jeton(ATELIER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ATELIER"));
    }

    @Test
    void utilisateurs_client_renvoie403() throws Exception {
        mvc.perform(get("/api/utilisateurs").with(jeton(SARRA))).andExpect(status().isForbidden());
        verifyNoInteractions(utilisateurService);
    }

    @Test
    void utilisateurs_atelier_renvoie403() throws Exception {
        mvc.perform(get("/api/utilisateurs").with(jeton(ATELIER))).andExpect(status().isForbidden());
    }

    @Test
    void utilisateurs_admin_renvoie200() throws Exception {
        when(utilisateurService.lister()).thenReturn(List.of());
        mvc.perform(get("/api/utilisateurs").with(jeton(ADMIN))).andExpect(status().isOk());
    }
}
