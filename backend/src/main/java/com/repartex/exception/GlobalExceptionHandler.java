package com.repartex.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Transforme les erreurs en réponses JSON claires pour le frontend. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(ResourceNotFoundException e) {
        return erreur(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    @ExceptionHandler(TransitionInvalideException.class)
    public ResponseEntity<Map<String, Object>> conflit(TransitionInvalideException e) {
        return erreur(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    @ExceptionHandler(EmailDejaUtiliseException.class)
    public ResponseEntity<Map<String, Object>> emailPris(EmailDejaUtiliseException e) {
        return erreur(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    @ExceptionHandler(IdentifiantsInvalidesException.class)
    public ResponseEntity<Map<String, Object>> identifiants(IdentifiantsInvalidesException e) {
        return erreur(HttpStatus.UNAUTHORIZED, e.getMessage(), null);
    }

    @ExceptionHandler(AccesRefuseException.class)
    public ResponseEntity<Map<String, Object>> accesRefuse(AccesRefuseException e) {
        return erreur(HttpStatus.FORBIDDEN, e.getMessage(), null);
    }

    // Levée par @PreAuthorize quand le rôle ne convient pas
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> roleInsuffisant(AccessDeniedException e) {
        return erreur(HttpStatus.FORBIDDEN, "Accès refusé pour votre profil", null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException e) {
        Map<String, String> champs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> champs.put(f.getField(), f.getDefaultMessage()));
        return erreur(HttpStatus.BAD_REQUEST, "Données invalides", champs);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> donneesInvalides(IllegalArgumentException e) {
        return erreur(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonIllisible(HttpMessageNotReadableException e) {
        return erreur(HttpStatus.BAD_REQUEST,
                "Requête illisible (JSON mal formé ou valeur inconnue pour un type/statut/rôle)", null);
    }

    public static Map<String, Object> corps(HttpStatus status, String message, Object details) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("message", message);
        if (details != null) {
            body.put("details", details);
        }
        return body;
    }

    private ResponseEntity<Map<String, Object>> erreur(HttpStatus status, String message, Object details) {
        return ResponseEntity.status(status).body(corps(status, message, details));
    }
}
