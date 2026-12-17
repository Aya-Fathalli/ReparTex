package com.repartex.exception;

/** Levée quand un changement de statut n'est pas autorisé (renvoie 409). */
public class TransitionInvalideException extends RuntimeException {

    public TransitionInvalideException(String message) {
        super(message);
    }
}
