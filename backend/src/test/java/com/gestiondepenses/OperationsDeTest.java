package com.gestiondepenses;

import com.gestiondepenses.entity.Categorie;
import com.gestiondepenses.entity.Depense;
import com.gestiondepenses.entity.Revenu;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.pattern.valueobject.DetailsOperation;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Fabrique d'objets de test : évite de répéter les mêmes constructeurs dans chaque test. */
public final class OperationsDeTest {

    private static final String SOURCE_PAR_DEFAUT = "Employeur";

    private OperationsDeTest() {
        // Classe utilitaire : pas d'instance
    }

    public static Utilisateur unUtilisateur() {
        return new Utilisateur("Sara", "sara@mail.com", "HASH");
    }

    public static DetailsOperation details(String montant, LocalDate date, String description) {
        return new DetailsOperation(new BigDecimal(montant), date, description);
    }

    public static Revenu unRevenu(Utilisateur utilisateur, String montant, LocalDate date, String description) {
        return new Revenu(details(montant, date, description), utilisateur, SOURCE_PAR_DEFAUT);
    }

    public static Depense uneDepense(Utilisateur utilisateur, String montant, LocalDate date, String description) {
        return new Depense(details(montant, date, description), utilisateur, null);
    }

    public static Depense uneDepense(Utilisateur utilisateur, String montant, Categorie categorie) {
        return new Depense(details(montant, LocalDate.now(), "Achat"), utilisateur, categorie);
    }
}
