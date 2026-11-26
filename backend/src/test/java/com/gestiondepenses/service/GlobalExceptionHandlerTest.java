package com.gestiondepenses.service;

import com.gestiondepenses.dto.ErreurResponse;
import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.exception.ConflitException;
import com.gestiondepenses.exception.DonneeInvalideException;
import com.gestiondepenses.exception.ExportException;
import com.gestiondepenses.exception.GlobalExceptionHandler;
import com.gestiondepenses.exception.NonAuthentifieException;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

/** Vérifie que chaque exception métier est traduite en bon code HTTP avec un message clair. */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void ressourceIntrouvable_donne404() {
        ResponseEntity<ErreurResponse> reponse =
                handler.erreurApplicative(RessourceIntrouvableException.categorieIntrouvable());

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(reponse.getBody().message()).isEqualTo("Catégorie introuvable");
    }

    @Test
    void donneeInvalide_donne400() {
        ResponseEntity<ErreurResponse> reponse =
                handler.erreurApplicative(DonneeInvalideException.moisInvalide());

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void conflit_donne409() {
        ResponseEntity<ErreurResponse> reponse =
                handler.erreurApplicative(ConflitException.emailDejaUtilise());

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void nonAuthentifie_donne401() {
        ResponseEntity<ErreurResponse> reponse =
                handler.erreurApplicative(NonAuthentifieException.connexionRequise());

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void exportImpossible_donne500_etGardeLaCauseOriginale() {
        IOException cause = new IOException("disque plein");
        ExportException exception = new ExportException(FormatExport.PDF, cause);

        ResponseEntity<ErreurResponse> reponse = handler.erreurApplicative(exception);

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(exception.getCause()).isSameAs(cause);
        assertThat(reponse.getBody().message()).contains("PDF");
    }

    @Test
    void contrainteDeLaBaseViolee_donne409() {
        ResponseEntity<ErreurResponse> reponse =
                handler.contrainteBaseViolee(new DataIntegrityViolationException("doublon"));

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void erreurInattendue_neRevelePasLesDetailsTechniques() {
        ResponseEntity<ErreurResponse> reponse =
                handler.erreurInattendue(new IllegalStateException("détail interne secret"));

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(reponse.getBody().message()).doesNotContain("secret");
    }
}
