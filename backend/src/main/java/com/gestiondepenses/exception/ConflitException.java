package com.gestiondepenses.exception;

import org.springframework.http.HttpStatus;

/** Conflit avec l'état actuel des données (doublon, élément utilisé...) -> HTTP 409. */
public class ConflitException extends ApplicationException {

    private ConflitException(String message) {
        super(HttpStatus.CONFLICT, message);
    }

    public static ConflitException emailDejaUtilise() {
        return new ConflitException("Un compte existe déjà avec cet email");
    }

    public static ConflitException emailUtiliseParUnAutreCompte() {
        return new ConflitException("Cet email est déjà utilisé par un autre compte");
    }

    public static ConflitException nomCategorieDejaPris() {
        return new ConflitException("Une catégorie portant ce nom existe déjà");
    }

    public static ConflitException categorieContientDesDepenses() {
        return new ConflitException("Impossible de supprimer une catégorie qui contient des dépenses");
    }

    public static ConflitException donneeDejaExistanteOuUtilisee() {
        return new ConflitException("Cette donnée existe déjà ou est utilisée ailleurs");
    }
}
