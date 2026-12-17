package com.repartex.controller;

import com.repartex.dto.DemandeReparationRequest;
import com.repartex.exception.ResourceNotFoundException;
import com.repartex.exception.TransitionInvalideException;
import com.repartex.model.DemandeReparation;
import com.repartex.model.Statut;
import com.repartex.model.TypeDegat;
import com.repartex.model.TypeVetement;
import com.repartex.service.DemandeReparationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests de la couche web : codes HTTP, JSON renvoyé, validation des données. */
@WebMvcTest(DemandeReparationController.class)
class DemandeReparationControllerTest {

    private static final String JSON_VALIDE = """
            {"nomClient":"Sarra","emailClient":"sarra@example.com",
             "typeVetement":"JEAN","typeDegat":"OURLET","description":"urgent"}
            """;

    @Autowired
    private MockMvc mvc;

    @MockBean
    private DemandeReparationService service;

    private DemandeReparation demande(Long id, Statut statut) {
        DemandeReparation d = new DemandeReparation();
        d.setId(id);
        d.setNomClient("Sarra");
        d.setEmailClient("sarra@example.com");
        d.setTypeVetement(TypeVetement.JEAN);
        d.setTypeDegat(TypeDegat.OURLET);
        d.setStatut(statut);
        d.setPrixEstime(new BigDecimal("12.0"));
        return d;
    }

    @Test
    void get_lister_renvoie200EtLaListe() throws Exception {
        when(service.lister(null)).thenReturn(List.of(demande(1L, Statut.DEPOSEE), demande(2L, Statut.EN_COURS)));

        mvc.perform(get("/api/demandes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nomClient").value("Sarra"));
    }

    @Test
    void get_filtreParStatut_transmisAuService() throws Exception {
        when(service.lister(Statut.DEPOSEE)).thenReturn(List.of(demande(1L, Statut.DEPOSEE)));

        mvc.perform(get("/api/demandes").param("statut", "DEPOSEE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].statut").value("DEPOSEE"));
    }

    @Test
    void get_idInexistant_renvoie404() throws Exception {
        when(service.trouver(99L)).thenThrow(new ResourceNotFoundException("Demande 99 introuvable"));

        mvc.perform(get("/api/demandes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Demande 99 introuvable"));
    }

    @Test
    void post_valide_renvoie201() throws Exception {
        when(service.creer(any(DemandeReparationRequest.class))).thenReturn(demande(7L, Statut.DEPOSEE));

        mvc.perform(post("/api/demandes").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.prixEstime").value(12.0));
    }

    @Test
    void post_champsManquants_renvoie400AvecLesDetails() throws Exception {
        mvc.perform(post("/api/demandes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomClient\":\"\",\"emailClient\":\"pas-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.nomClient").exists())
                .andExpect(jsonPath("$.details.emailClient").exists())
                .andExpect(jsonPath("$.details.typeVetement").exists());
        verify(service, never()).creer(any());
    }

    @Test
    void post_typeInconnu_renvoie400() throws Exception {
        mvc.perform(post("/api/demandes").contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDE.replace("JEAN", "CHAUSSURE")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void put_valide_renvoie200() throws Exception {
        when(service.modifier(eq(1L), any(DemandeReparationRequest.class))).thenReturn(demande(1L, Statut.DEPOSEE));

        mvc.perform(put("/api/demandes/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDE))
                .andExpect(status().isOk());
    }

    @Test
    void delete_renvoie204() throws Exception {
        mvc.perform(delete("/api/demandes/1")).andExpect(status().isNoContent());
        verify(service).supprimer(1L);
    }

    @Test
    void patch_statutInterdit_renvoie409() throws Exception {
        when(service.changerStatut(1L, Statut.TERMINEE))
                .thenThrow(new TransitionInvalideException("Passage de DEPOSEE à TERMINEE non autorisé"));

        mvc.perform(patch("/api/demandes/1/statut").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\":\"TERMINEE\"}"))
                .andExpect(status().isConflict());
    }
}
