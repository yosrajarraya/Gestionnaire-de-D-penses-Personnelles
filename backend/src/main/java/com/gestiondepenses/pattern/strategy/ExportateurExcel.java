package com.gestiondepenses.pattern.strategy;

import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.entity.OperationFinanciere;
import com.gestiondepenses.entity.Rapport;
import com.gestiondepenses.exception.ExportException;
import com.gestiondepenses.pattern.valueobject.ResumeFinancier;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/** Stratégie d'export Excel (.xlsx) avec Apache POI. */
@Component
public class ExportateurExcel implements ExportateurRapport {

    private static final String NOM_FEUILLE = "Rapport";
    private static final int COLONNE_LIBELLE = 0;
    private static final int COLONNE_VALEUR = 1;
    private static final int LIGNES_VIDES_ENTRE_BLOCS = 1;

    @Override
    public FormatExport formatGere() {
        return FormatExport.EXCEL;
    }

    @Override
    public FichierExporte exporter(Rapport rapport) {
        // try-with-resources : le classeur et le flux sont fermés automatiquement
        try (XSSFWorkbook classeur = new XSSFWorkbook();
             ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {

            Sheet feuille = classeur.createSheet(NOM_FEUILLE);
            int ligne = ecrireResume(feuille, rapport);
            ligne = ecrireEnteteOperations(feuille, ligne + LIGNES_VIDES_ENTRE_BLOCS);
            ecrireOperations(feuille, ligne, rapport.getOperations());
            ajusterLargeurColonnes(feuille);

            classeur.write(sortie);
            return FichierExporte.de(formatGere(), rapport.getNomFichier(), sortie.toByteArray());
        } catch (IOException e) {
            throw new ExportException(formatGere(), e);
        }
    }

    /** Écrit le titre, la période et les totaux. Retourne l'index de la prochaine ligne libre. */
    private int ecrireResume(Sheet feuille, Rapport rapport) {
        ResumeFinancier resume = rapport.getResume();
        int ligne = 0;
        ecrireTexte(feuille.createRow(ligne++), LibellesRapport.TITRE, "");
        ecrireTexte(feuille.createRow(ligne++), LibellesRapport.PERIODE,
                LibellesRapport.periodeEnTexte(rapport.getPeriode()));
        ecrireNombre(feuille.createRow(ligne++), LibellesRapport.TOTAL_REVENUS, resume.totalRevenus().doubleValue());
        ecrireNombre(feuille.createRow(ligne++), LibellesRapport.TOTAL_DEPENSES, resume.totalDepenses().doubleValue());
        ecrireNombre(feuille.createRow(ligne++), LibellesRapport.SOLDE, resume.solde().doubleValue());
        ecrireNombre(feuille.createRow(ligne++), LibellesRapport.TAUX_EPARGNE, resume.tauxEpargne().doubleValue());
        return ligne;
    }

    private int ecrireEnteteOperations(Sheet feuille, int ligne) {
        Row entete = feuille.createRow(ligne);
        List<String> colonnes = LibellesRapport.COLONNES_OPERATIONS;
        for (int colonne = 0; colonne < colonnes.size(); colonne++) {
            entete.createCell(colonne).setCellValue(colonnes.get(colonne));
        }
        return ligne + 1;
    }

    private void ecrireOperations(Sheet feuille, int premiereLigne, List<OperationFinanciere> operations) {
        int ligne = premiereLigne;
        for (OperationFinanciere operation : operations) {
            Row row = feuille.createRow(ligne++);
            row.createCell(0).setCellValue(operation.getDateOperation().toString());
            row.createCell(1).setCellValue(operation.libelleType());
            row.createCell(2).setCellValue(LibellesRapport.texteOuVide(operation.detail()));
            row.createCell(3).setCellValue(LibellesRapport.texteOuVide(operation.getDescription()));
            row.createCell(4).setCellValue(operation.impactSurSolde().doubleValue());
        }
    }

    private void ajusterLargeurColonnes(Sheet feuille) {
        for (int colonne = 0; colonne < LibellesRapport.COLONNES_OPERATIONS.size(); colonne++) {
            feuille.autoSizeColumn(colonne);
        }
    }

    private void ecrireTexte(Row row, String libelle, String valeur) {
        row.createCell(COLONNE_LIBELLE).setCellValue(libelle);
        row.createCell(COLONNE_VALEUR).setCellValue(valeur);
    }

    private void ecrireNombre(Row row, String libelle, double valeur) {
        row.createCell(COLONNE_LIBELLE).setCellValue(libelle);
        row.createCell(COLONNE_VALEUR).setCellValue(valeur);
    }
}
