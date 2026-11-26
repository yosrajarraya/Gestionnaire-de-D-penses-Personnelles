package com.gestiondepenses.exception;

import com.gestiondepenses.entity.FormatExport;
import org.springframework.http.HttpStatus;

/**
 * Erreur technique pendant la création d'un fichier d'export -> HTTP 500.
 * On garde la cause d'origine (IOException, DocumentException...) pour retrouver le problème dans les logs.
 */
public class ExportException extends ApplicationException {

    public ExportException(FormatExport format, Throwable cause) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, "Impossible de générer le fichier d'export " + format, cause);
    }
}
