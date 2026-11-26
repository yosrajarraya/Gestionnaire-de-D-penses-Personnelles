package com.gestiondepenses.pattern;

import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.entity.OperationFinanciere;
import com.gestiondepenses.entity.Rapport;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.DonneeInvalideException;
import com.gestiondepenses.pattern.builder.RapportBuilder;
import com.gestiondepenses.pattern.factory.ExportateurFactory;
import com.gestiondepenses.pattern.strategy.ExportateurCSV;
import com.gestiondepenses.pattern.strategy.ExportateurExcel;
import com.gestiondepenses.pattern.strategy.ExportateurPDF;
import com.gestiondepenses.pattern.strategy.ExportateurRapport;
import com.gestiondepenses.pattern.strategy.FichierExporte;
import com.gestiondepenses.pattern.valueobject.Periode;
import com.gestiondepenses.pattern.valueobject.ResumeFinancier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static com.gestiondepenses.OperationsDeTest.unUtilisateur;
import static com.gestiondepenses.OperationsDeTest.uneDepense;
import static com.gestiondepenses.OperationsDeTest.unRevenu;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Teste la Factory, les 3 exportateurs (Strategy), le Builder et les Value Objects. */
class ExportateursTest {

    private Rapport rapport;
    private ExportateurFactory factory;

    @BeforeEach
    void preparer() {
        Utilisateur utilisateur = unUtilisateur();
        List<OperationFinanciere> operations = List.of(
                unRevenu(utilisateur, "1000", LocalDate.of(2026, 11, 1), "Salaire; prime"),
                uneDepense(utilisateur, "250", LocalDate.of(2026, 11, 3), "Courses"));

        Periode periode = new Periode(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));
        ResumeFinancier resume = ResumeFinancier.de(new BigDecimal("1000"), new BigDecimal("250"));

        rapport = new RapportBuilder().pourUtilisateur(utilisateur).surPeriode(periode)
                .avecResume(resume).auFormat(FormatExport.CSV).build();
        rapport.setOperations(operations);

        factory = new ExportateurFactory(List.of(new ExportateurPDF(), new ExportateurExcel(), new ExportateurCSV()));
    }

    @Test
    void factory_retourneLExportateurCorrespondantAuFormat() {
        assertThat(factory.creer(FormatExport.PDF)).isInstanceOf(ExportateurPDF.class);
        assertThat(factory.creer(FormatExport.EXCEL)).isInstanceOf(ExportateurExcel.class);
        assertThat(factory.creer(FormatExport.CSV)).isInstanceOf(ExportateurCSV.class);
    }

    @Test
    void factory_refuseUnFormatSansExportateur() {
        ExportateurFactory factoryIncomplete = new ExportateurFactory(List.of(new ExportateurCSV()));

        assertThatThrownBy(() -> factoryIncomplete.creer(FormatExport.PDF))
                .isInstanceOf(DonneeInvalideException.class);
    }

    @Test
    void exportCsv_contientLeResumeEtLesOperations() {
        FichierExporte fichier = factory.creer(FormatExport.CSV).exporter(rapport);
        String contenu = new String(fichier.contenu(), StandardCharsets.UTF_8);

        assertThat(fichier.nomFichier()).isEqualTo("rapport_2026-11-01_2026-11-30.csv");
        assertThat(fichier.typeContenu()).isEqualTo("text/csv");
        assertThat(contenu).contains("Total des revenus;1000.00");
        assertThat(contenu).contains("Solde;750.00");
        assertThat(contenu).contains("\"Salaire; prime\""); // valeur avec ";" entourée de guillemets
        assertThat(contenu).contains("Dépense");
    }

    @Test
    void exportPdf_produitUnVraiFichierPdf() {
        FichierExporte fichier = factory.creer(FormatExport.PDF).exporter(rapport);

        assertThat(fichier.nomFichier()).endsWith(".pdf");
        assertThat(new String(fichier.contenu(), 0, 4, StandardCharsets.ISO_8859_1)).isEqualTo("%PDF");
    }

    @Test
    void exportExcel_produitUnFichierXlsx() {
        FichierExporte fichier = factory.creer(FormatExport.EXCEL).exporter(rapport);

        assertThat(fichier.nomFichier()).endsWith(".xlsx");
        // Un fichier .xlsx est une archive ZIP : il commence par "PK"
        assertThat(new String(fichier.contenu(), 0, 2, StandardCharsets.ISO_8859_1)).isEqualTo("PK");
    }

    @Test
    void chaqueExportateurDeclareSonFormat() {
        List<ExportateurRapport> exportateurs =
                List.of(new ExportateurPDF(), new ExportateurExcel(), new ExportateurCSV());

        assertThat(exportateurs).extracting(ExportateurRapport::formatGere)
                .containsExactlyInAnyOrder(FormatExport.PDF, FormatExport.EXCEL, FormatExport.CSV);
    }

    @Test
    void builder_refuseUnRapportIncomplet() {
        RapportBuilder builder = new RapportBuilder().auFormat(FormatExport.PDF);

        assertThatThrownBy(builder::build).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void periode_refuseUneDateDeFinAvantLeDebut() {
        assertThatThrownBy(() -> new Periode(LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void periode_contientLesDatesDeLIntervalle() {
        Periode periode = new Periode(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertThat(periode.contient(LocalDate.of(2026, 11, 15))).isTrue();
        assertThat(periode.contient(LocalDate.of(2026, 12, 1))).isFalse();
    }
}
