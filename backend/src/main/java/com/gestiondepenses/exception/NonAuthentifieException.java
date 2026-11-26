package com.gestiondepenses.exception;

import org.springframework.http.HttpStatus;

/** Identifiants incorrects ou jeton absent/invalide -> HTTP 401. */
public class NonAuthentifieException extends ApplicationException {

    private NonAuthentifieException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }

    public static NonAuthentifieException identifiantsIncorrects() {
        return new NonAuthentifieException("Email ou mot de passe incorrect");
    }

    public static NonAuthentifieException connexionRequise() {
        return new NonAuthentifieException("Veuillez vous connecter");
    }
}
