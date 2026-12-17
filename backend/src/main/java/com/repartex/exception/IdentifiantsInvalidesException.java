package com.repartex.exception;

/** Levée quand l'email ou le mot de passe est incorrect (renvoie 401). */
public class IdentifiantsInvalidesException extends RuntimeException {

    public IdentifiantsInvalidesException() {
        super("Email ou mot de passe incorrect");
    }
}
