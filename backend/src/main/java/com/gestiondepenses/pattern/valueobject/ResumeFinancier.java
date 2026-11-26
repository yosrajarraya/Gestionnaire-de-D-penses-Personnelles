package com.gestiondepenses.pattern.valueobject;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * PATTERN : Value Object (immuable).
 * Résume les finances sur une période : totaux, solde et taux d'épargne.
 * Les calculs sont déclenchés par ServiceAnalyseFinanciere qui appelle la méthode de fabrique "de(...)".
 */
@Embeddable
public record ResumeFinancier(BigDecimal totalRevenus,
                              BigDecimal totalDepenses,
                              BigDecimal solde,
                              BigDecimal tauxEpargne) {

    private static final int NOMBRE_DECIMALES = 2;
    private static final BigDecimal CENT = BigDecimal.valueOf(100);

    /** Construit un résumé complet à partir des deux totaux. */
    public static ResumeFinancier de(BigDecimal totalRevenus, BigDecimal totalDepenses) {
        BigDecimal revenus = totalRevenus.setScale(NOMBRE_DECIMALES, RoundingMode.HALF_UP);
        BigDecimal depenses = totalDepenses.setScale(NOMBRE_DECIMALES, RoundingMode.HALF_UP);
        BigDecimal solde = revenus.subtract(depenses);
        return new ResumeFinancier(revenus, depenses, solde, calculerTauxEpargne(revenus, solde));
    }

    /** Taux d'épargne = solde / revenus x 100 (0 si aucun revenu, pour éviter la division par zéro). */
    private static BigDecimal calculerTauxEpargne(BigDecimal revenus, BigDecimal solde) {
        if (revenus.signum() == 0) {
            return BigDecimal.ZERO.setScale(NOMBRE_DECIMALES);
        }
        return solde.multiply(CENT).divide(revenus, NOMBRE_DECIMALES, RoundingMode.HALF_UP);
    }
}
