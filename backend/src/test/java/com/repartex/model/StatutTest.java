package com.repartex.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/** Vérifie toutes les règles du cycle de vie d'une demande. */
class StatutTest {

    @ParameterizedTest(name = "{0} -> {1} autorisé : {2}")
    @CsvSource({
            "DEPOSEE,  ACCEPTEE, true",
            "DEPOSEE,  ANNULEE,  true",
            "DEPOSEE,  EN_COURS, false",
            "DEPOSEE,  TERMINEE, false",
            "ACCEPTEE, EN_COURS, true",
            "ACCEPTEE, ANNULEE,  true",
            "ACCEPTEE, DEPOSEE,  false",
            "EN_COURS, TERMINEE, true",
            "EN_COURS, ANNULEE,  false",
            "TERMINEE, DEPOSEE,  false",
            "TERMINEE, ANNULEE,  false",
            "ANNULEE,  DEPOSEE,  false"
    })
    void transitions(Statut depart, Statut cible, boolean attendu) {
        assertThat(depart.peutPasserA(cible)).isEqualTo(attendu);
    }
}
