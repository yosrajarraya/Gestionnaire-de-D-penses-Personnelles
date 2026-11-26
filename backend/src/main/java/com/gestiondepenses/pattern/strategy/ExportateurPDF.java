package com.gestiondepenses.pattern.strategy;

import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.entity.OperationFinanciere;
import com.gestiondepenses.entity.Rapport;
import com.gestiondepenses.exception.ExportException;
import com.gestiondepenses.pattern.valueobject.ResumeFinancier;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;

/** Stratégie d'export PDF avec la bibliothèque OpenPDF. */
@Component
public class ExportateurPDF implements ExportateurRapport {

    private static final int TAILLE_TITRE = 18;
    private static final int TAILLE_TEXTE = 11;
    private static final int TAILLE_TABLEAU = 9;
    private static final float[] LARGEURS_COLONNES = {2f, 1.6f, 3f, 4f, 2f};
    private static final float LARGEUR_TABLEAU_EN_POURCENT = 100;
    private static final String LIGNE_VIDE = " ";
    private static final String SEPARATEUR_LIBELLE = " : ";

    @Override
    public FormatExport formatGere() {
        return FormatExport.PDF;
    }

    @Override
    public FichierExporte exporter(Rapport rapport) {
        Document document = new Document();
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(document, sortie);
            document.open();
            ecrireEntete(document, rapport);
            ecrireResume(document, rapport.getResume());
            document.add(construireTableau(rapport));
            document.close(); // le contenu n'est complet qu'après la fermeture du document
        } catch (DocumentException e) {
            throw new ExportException(formatGere(), e);
        }
        return FichierExporte.de(formatGere(), rapport.getNomFichier(), sortie.toByteArray());
    }

    private void ecrireEntete(Document document, Rapport rapport) throws DocumentException {
        document.add(new Paragraph(LibellesRapport.TITRE, FontFactory.getFont(FontFactory.HELVETICA_BOLD, TAILLE_TITRE)));
        document.add(ligneDeTexte(LibellesRapport.PERIODE, LibellesRapport.periodeEnTexte(rapport.getPeriode())));
        document.add(new Paragraph(LIGNE_VIDE));
    }

    private void ecrireResume(Document document, ResumeFinancier resume) throws DocumentException {
        document.add(ligneDeTexte(LibellesRapport.TOTAL_REVENUS, resume.totalRevenus().toPlainString()));
        document.add(ligneDeTexte(LibellesRapport.TOTAL_DEPENSES, resume.totalDepenses().toPlainString()));
        document.add(ligneDeTexte(LibellesRapport.SOLDE, resume.solde().toPlainString()));
        document.add(ligneDeTexte(LibellesRapport.TAUX_EPARGNE, resume.tauxEpargne().toPlainString()));
        document.add(new Paragraph(LIGNE_VIDE));
    }

    private Paragraph ligneDeTexte(String libelle, String valeur) {
        Font police = FontFactory.getFont(FontFactory.HELVETICA, TAILLE_TEXTE);
        return new Paragraph(libelle + SEPARATEUR_LIBELLE + valeur, police);
    }

    private PdfPTable construireTableau(Rapport rapport) throws DocumentException {
        PdfPTable tableau = new PdfPTable(LARGEURS_COLONNES.length);
        tableau.setWidthPercentage(LARGEUR_TABLEAU_EN_POURCENT);
        tableau.setWidths(LARGEURS_COLONNES);
        ajouterEnteteTableau(tableau);
        ajouterLignesTableau(tableau, rapport);
        return tableau;
    }

    private void ajouterEnteteTableau(PdfPTable tableau) {
        Font police = FontFactory.getFont(FontFactory.HELVETICA_BOLD, TAILLE_TABLEAU);
        for (String titre : LibellesRapport.COLONNES_OPERATIONS) {
            tableau.addCell(new Phrase(titre, police));
        }
    }

    private void ajouterLignesTableau(PdfPTable tableau, Rapport rapport) {
        Font police = FontFactory.getFont(FontFactory.HELVETICA, TAILLE_TABLEAU);
        for (OperationFinanciere operation : rapport.getOperations()) {
            tableau.addCell(new Phrase(operation.getDateOperation().toString(), police));
            tableau.addCell(new Phrase(operation.libelleType(), police));
            tableau.addCell(new Phrase(LibellesRapport.texteOuVide(operation.detail()), police));
            tableau.addCell(new Phrase(LibellesRapport.texteOuVide(operation.getDescription()), police));
            tableau.addCell(new Phrase(operation.impactSurSolde().toPlainString(), police));
        }
    }
}
