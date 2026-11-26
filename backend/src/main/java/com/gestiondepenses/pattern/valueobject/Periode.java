package com.gestiondepenses.pattern.valueobject;

import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * PATTERN : Value Object.
 * Une période est définie uniquement par ses valeurs (dateDebut, dateFin) et ne change jamais :
 * un "record" Java est immuable, donc parfait pour ce pattern.
 * Elle est stockée dans la table "rapport" grâce à @Embeddable.
 */
@Embeddable
public record Periode(LocalDate dateDebut, LocalDate dateFin) {

    public Periode {
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }
    }

    /** Crée la période couvrant un mois entier (du 1er au dernier jour). */
    public static Periode duMois(YearMonth mois) {
        return new Periode(mois.atDay(1), mois.atEndOfMonth());
    }

    public boolean estValide() {
        return !dateFin.isBefore(dateDebut);
    }

    public boolean contient(LocalDate date) {
        return !date.isBefore(dateDebut) && !date.isAfter(dateFin);
    }
}
