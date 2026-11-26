package com.gestiondepenses.dto;

import com.gestiondepenses.pattern.valueobject.DetailsOperation;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Ce que RevenuRequest et DepenseRequest ont en commun.
 * Évite de répéter la conversion vers DetailsOperation dans chaque requête.
 */
public interface DonneesOperationRequest {

    BigDecimal montant();

    LocalDate dateOperation();

    String description();

    default DetailsOperation versDetails() {
        return new DetailsOperation(montant(), dateOperation(), description());
    }
}
