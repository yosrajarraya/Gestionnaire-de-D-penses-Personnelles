package com.gestiondepenses.pattern.strategy;

import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.entity.OperationFinanciere;
import com.gestiondepenses.entity.Rapport;
import com.gestiondepenses.pattern.valueobject.ResumeFinancier;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

/** Stratégie d'export CSV (séparateur ";" pour une ouverture directe dans Excel en français). */
@Component
public class ExportateurCSV implements ExportateurRapport {

    private static final String SEPARATEUR = ";";
    private static final String FIN_DE_LIGNE = "\r\n";
    private static final String BOM_UTF8 = "\uFEFF"; // permet à Excel d'afficher correctement les accents
    private static final String GUILLEMET = "\"";

    @Override
    public FormatExport formatGere() {
        return FormatExport.CSV;
    }

    @Override
    public FichierExporte exporter(Rapport rapport) {
        StringBuilder csv = new StringBuilder(BOM_UTF8);
        ajouterResume(csv, rapport);
        ajouterEnteteOperations(csv);
        ajouterOperations(csv, rapport.getOperations());

        byte[] contenu = csv.toString().getBytes(StandardCharsets.UTF_8);
        return FichierExporte.de(formatGere(), rapport.getNomFichier(), contenu);
    }

    private void ajouterResume(StringBuilder csv, Rapport rapport) {
        ResumeFinancier resume = rapport.getResume();
        ajouterLigne(csv, LibellesRapport.TITRE);
        ajouterLigne(csv, LibellesRapport.PERIODE,
                rapport.getPeriode().dateDebut().toString(), rapport.getPeriode().dateFin().toString());
        ajouterLigne(csv, LibellesRapport.TOTAL_REVENUS, resume.totalRevenus().toPlainString());
        ajouterLigne(csv, LibellesRapport.TOTAL_DEPENSES, resume.totalDepenses().toPlainString());
        ajouterLigne(csv, LibellesRapport.SOLDE, resume.solde().toPlainString());
        ajouterLigne(csv, LibellesRapport.TAUX_EPARGNE, resume.tauxEpargne().toPlainString());
        ajouterLigne(csv, "");
    }

    private void ajouterEnteteOperations(StringBuilder csv) {
        ajouterLigne(csv, LibellesRapport.COLONNES_OPERATIONS.toArray(new String[0]));
    }

    private void ajouterOperations(StringBuilder csv, List<OperationFinanciere> operations) {
        for (OperationFinanciere operation : operations) {
            ajouterLigne(csv,
                    operation.getDateOperation().toString(),
                    operation.libelleType(),
                    operation.detail(),
                    operation.getDescription(),
                    operation.impactSurSolde().toPlainString());
        }
    }

    private void ajouterLigne(StringBuilder csv, String... valeurs) {
        for (int position = 0; position < valeurs.length; position++) {
            if (position > 0) {
                csv.append(SEPARATEUR);
            }
            csv.append(echapper(valeurs[position]));
        }
        csv.append(FIN_DE_LIGNE);
    }

    /** Entoure de guillemets les valeurs qui contiennent un caractère spécial. */
    private String echapper(String valeur) {
        if (valeur == null) {
            return "";
        }
        return contientCaractereSpecial(valeur)
                ? GUILLEMET + valeur.replace(GUILLEMET, GUILLEMET + GUILLEMET) + GUILLEMET
                : valeur;
    }

    private boolean contientCaractereSpecial(String valeur) {
        return valeur.contains(SEPARATEUR) || valeur.contains(GUILLEMET)
                || valeur.contains("\n") || valeur.contains("\r");
    }
}
