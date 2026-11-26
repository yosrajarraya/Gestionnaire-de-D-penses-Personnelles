package com.gestiondepenses.pattern.strategy;

import com.gestiondepenses.pattern.valueobject.Periode;

import java.util.List;

/** Textes communs aux exports PDF, Excel et CSV : modifiés ici, ils changent partout. */
final class LibellesRapport {

    static final String TITRE = "Rapport financier";
    static final String PERIODE = "Période";
    static final String TOTAL_REVENUS = "Total des revenus";
    static final String TOTAL_DEPENSES = "Total des dépenses";
    static final String SOLDE = "Solde";
    static final String TAUX_EPARGNE = "Taux d'épargne (%)";

    static final List<String> COLONNES_OPERATIONS =
            List.of("Date", "Type", "Détail", "Description", "Montant");

    private LibellesRapport() {
        // Classe utilitaire : pas d'instance
    }

    static String periodeEnTexte(Periode periode) {
        return "du " + periode.dateDebut() + " au " + periode.dateFin();
    }

    static String texteOuVide(String valeur) {
        return valeur == null ? "" : valeur;
    }
}
