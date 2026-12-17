package com.repartex.exception;

/** Levée quand une demande ou un atelier n'existe pas (renvoie 404). */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
