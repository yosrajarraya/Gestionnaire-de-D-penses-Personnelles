package com.gestiondepenses.exception;

import org.springframework.http.HttpStatus;

/** Donnée refusée par une règle métier -> HTTP 400. */
public class DonneeInvalideException extends ApplicationException {

    public DonneeInvalideException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }

    public static DonneeInvalideException ancienMotDePasseIncorrect() {
        return new DonneeInvalideException("L'ancien mot de passe est incorrect");
    }

    public static DonneeInvalideException moisInvalide() {
        return new DonneeInvalideException("Le mois doit avoir le format AAAA-MM (ex. 2026-11)");
    }

    public static DonneeInvalideException formatExportNonSupporte(String format) {
        return new DonneeInvalideException("Format d'export non supporté : " + format);
    }
}
