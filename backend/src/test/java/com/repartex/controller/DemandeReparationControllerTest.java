package com.repartex.controller;

import com.repartex.dto.DemandeReparationRequest;
import com.repartex.exception.ResourceNotFoundException;
import com.repartex.exception.TransitionInvalideException;
import com.repartex.model.DemandeReparation;
import com.repartex.model.Statut;
import com.repartex.model.TypeDegat;
import com.repartex.model.TypeVetement;
import com.repartex.security.SecurityConfig;
import com.repartex.security.UtilisateurConnecte;
import com.repartex.service.DemandeReparationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static com.repartex.TestUtilisateurs.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests de la couche web : sécurité, codes HTTP, JSON renvoyé, validation. */
@WebMvcTest(DemandeReparationController.class)
@Import(SecurityConfig.class)
class DemandeReparationControllerTest {

    private static final String JSON_VALIDE = """
            {"typeVetement":"JEAN","typeDegat":"OURLET","description":"urgent"}
            """;

    @Autowired
    private MockMvc mvc;

    @MockBean
    private DemandeReparationService service;

    private DemandeReparation demande(Long id, Statut statut) {
        DemandeReparation d = new DemandeReparation();
        d.setId(id);
        d.setNomClient("Sarra Ben Ali");
        d.setEmailClient("sarra@example.com");
        d.setTypeVetement(TypeVetement.JEAN);
        d.setTypeDegat(TypeDegat.OURLET);
        d.setStatut(statut);
        d.setPrixEstime(new BigDecimal("12.0"));
        return d;
    }

    @Test
    void sansJeton_renvoie401() throws Exception {
        mvc.perform(get("/api/demandes")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Connexion requise"));
        verifyNoInteractions(service);
    }

    @Test
    void get_lister_transmetLUtilisateurConnecte() throws Exception {
        when(service.lister(null, SARRA)).thenReturn(List.of(demande(1L, Statut.DEPOSEE)));

        mvc.perform(get("/api/demandes").with(jeton(SARRA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nomClient").value("Sarra Ben Ali"));
    }

    @Test
    void get_filtreParStatut() throws Exception {
        when(service.lister(Statut.DEPOSEE, ATELIER)).thenReturn(List.of(demande(1L, Statut.DEPOSEE)));

        mvc.perform(get("/api/demandes").param("statut", "DEPOSEE").with(jeton(ATELIER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].statut").value("DEPOSEE"));
    }

    @Test
    void get_idInexistant_renvoie404() throws Exception {
        when(service.trouver(eq(99L), any(UtilisateurConnecte.class)))
                .thenThrow(new ResourceNotFoundException("Demande 99 introuvable"));

        mvc.perform(get("/api/demandes/99").with(jeton(ADMIN)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Demande 99 introuvable"));
    }

    @Test
    void post_valide_renvoie201() throws Exception {
        when(service.creer(any(DemandeReparationRequest.class), eq(SARRA))).thenReturn(demande(7L, Statut.DEPOSEE));

        mvc.perform(post("/api/demandes").with(jeton(SARRA))
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.prixEstime").value(12.0));
    }

    @Test
    void post_champsManquants_renvoie400AvecLesDetails() throws Exception {
        mvc.perform(post("/api/demandes").with(jeton(SARRA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"emailClient\":\"pas-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.emailClient").exists())
                .andExpect(jsonPath("$.details.typeVetement").exists())
                .andExpect(jsonPath("$.details.typeDegat").exists());
        verify(service, never()).creer(any(), any());
    }

    @Test
    void post_typeInconnu_renvoie400() throws Exception {
        mvc.perform(post("/api/demandes").with(jeton(SARRA))
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDE.replace("JEAN", "CHAUSSURE")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void delete_renvoie204() throws Exception {
        mvc.perform(delete("/api/demandes/1").with(jeton(ADMIN))).andExpect(status().isNoContent());
        verify(service).supprimer(1L, ADMIN);
    }

    @Test
    void patch_statutInterdit_renvoie409() throws Exception {
        when(service.changerStatut(1L, Statut.TERMINEE, ATELIER))
                .thenThrow(new TransitionInvalideException("Passage de DEPOSEE à TERMINEE non autorisé"));

        mvc.perform(patch("/api/demandes/1/statut").with(jeton(ATELIER))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\":\"TERMINEE\"}"))
                .andExpect(status().isConflict());
    }
}
