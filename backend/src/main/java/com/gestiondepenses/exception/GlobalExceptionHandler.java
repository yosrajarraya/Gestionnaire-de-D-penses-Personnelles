package com.gestiondepenses.exception;

import com.gestiondepenses.dto.ErreurResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestion centralisée des erreurs : les controllers et les services n'ont pas besoin de try/catch.
 * Chaque méthode traite UN type d'erreur ; Spring choisit le handler le plus précis.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Toutes nos exceptions métier : le statut HTTP est porté par l'exception elle-même. */
    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErreurResponse> erreurApplicative(ApplicationException exception) {
        if (exception.getStatut().is5xxServerError()) {
            LOGGER.error("Erreur applicative", exception);
        }
        return repondre(exception.getStatut(), exception.getMessage());
    }

    /** Erreurs de validation (@Valid) : on renvoie le message de chaque champ en erreur. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurResponse> validationEchouee(MethodArgumentNotValidException exception) {
        Map<String, String> erreursParChamp = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(erreur -> erreursParChamp.putIfAbsent(erreur.getField(), erreur.getDefaultMessage()));

        ErreurResponse corps = new ErreurResponse(HttpStatus.BAD_REQUEST.value(),
                "Certaines données sont invalides", erreursParChamp, LocalDateTime.now());
        return ResponseEntity.badRequest().body(corps);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErreurResponse> requeteIllisible(Exception exception) {
        return repondre(HttpStatus.BAD_REQUEST,
                "Requête incorrecte : vérifiez le format des données envoyées");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErreurResponse> adresseInconnue(NoResourceFoundException exception) {
        return repondre(HttpStatus.NOT_FOUND, "Adresse introuvable");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErreurResponse> methodeNonSupportee(HttpRequestMethodNotSupportedException exception) {
        return repondre(HttpStatus.METHOD_NOT_ALLOWED, "Méthode HTTP non supportée pour cette adresse");
    }

    /** Contrainte de la base violée (ex. deux inscriptions simultanées avec le même email). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurResponse> contrainteBaseViolee(DataIntegrityViolationException exception) {
        LOGGER.warn("Contrainte d'intégrité violée", exception);
        return repondre(HttpStatus.CONFLICT, ConflitException.donneeDejaExistanteOuUtilisee().getMessage());
    }

    /** Filet de sécurité : toute erreur imprévue est journalisée, sans détail technique pour le client. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurResponse> erreurInattendue(Exception exception) {
        LOGGER.error("Erreur inattendue", exception);
        return repondre(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur inattendue est survenue");
    }

    private ResponseEntity<ErreurResponse> repondre(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(ErreurResponse.de(statut.value(), message));
    }
}
