package com.repartex.exception;

/** Levée quand l'utilisateur connecté n'a pas le droit de faire l'action (renvoie 403). */
public class AccesRefuseException extends RuntimeException {

    public AccesRefuseException(String message) {
        super(message);
    }
}
