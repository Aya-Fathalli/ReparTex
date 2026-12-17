package com.repartex.model;

import java.util.Map;
import java.util.Set;

/**
 * Cycle de vie d'une demande de réparation.
 * DEPOSEE -> ACCEPTEE -> EN_COURS -> TERMINEE, avec annulation possible avant EN_COURS.
 */
public enum Statut {
    DEPOSEE, ACCEPTEE, EN_COURS, TERMINEE, ANNULEE;

    private static final Map<Statut, Set<Statut>> TRANSITIONS = Map.of(
            DEPOSEE, Set.of(ACCEPTEE, ANNULEE),
            ACCEPTEE, Set.of(EN_COURS, ANNULEE),
            EN_COURS, Set.of(TERMINEE),
            TERMINEE, Set.of(),
            ANNULEE, Set.of()
    );

    /** Indique si l'on peut passer de ce statut au statut cible. */
    public boolean peutPasserA(Statut cible) {
        return TRANSITIONS.get(this).contains(cible);
    }
}
