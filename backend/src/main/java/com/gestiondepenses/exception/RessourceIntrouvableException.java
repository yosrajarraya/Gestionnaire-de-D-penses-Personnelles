package com.gestiondepenses.exception;

import org.springframework.http.HttpStatus;

/** Ressource inexistante (ou appartenant à un autre utilisateur) -> HTTP 404. */
public class RessourceIntrouvableException extends ApplicationException {

    private RessourceIntrouvableException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }

    public static RessourceIntrouvableException utilisateurIntrouvable() {
        return new RessourceIntrouvableException("Utilisateur introuvable");
    }

    public static RessourceIntrouvableException categorieIntrouvable() {
        return new RessourceIntrouvableException("Catégorie introuvable");
    }

    public static RessourceIntrouvableException operationIntrouvable() {
        return new RessourceIntrouvableException("Opération introuvable");
    }

    public static RessourceIntrouvableException revenuIntrouvable() {
        return new RessourceIntrouvableException("Revenu introuvable");
    }

    public static RessourceIntrouvableException depenseIntrouvable() {
        return new RessourceIntrouvableException("Dépense introuvable");
    }

    public static RessourceIntrouvableException rapportIntrouvable() {
        return new RessourceIntrouvableException("Rapport introuvable");
    }
}
