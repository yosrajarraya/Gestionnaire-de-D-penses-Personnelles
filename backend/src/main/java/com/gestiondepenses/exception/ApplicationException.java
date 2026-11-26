package com.gestiondepenses.exception;

import org.springframework.http.HttpStatus;

/**
 * Mère de toutes les exceptions de l'application.
 * Elle est NON vérifiée (RuntimeException) : l'appelant ne peut rien y réparer,
 * l'erreur remonte jusqu'à GlobalExceptionHandler qui la traduit en réponse HTTP.
 */
public abstract class ApplicationException extends RuntimeException {

    private final HttpStatus statut;

    protected ApplicationException(HttpStatus statut, String message) {
        super(message);
        this.statut = statut;
    }

    protected ApplicationException(HttpStatus statut, String message, Throwable cause) {
        super(message, cause);
        this.statut = statut;
    }

    public HttpStatus getStatut() {
        return statut;
    }
}
