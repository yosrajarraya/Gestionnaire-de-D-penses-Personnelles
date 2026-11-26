package com.gestiondepenses.pattern.valueobject;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * PATTERN : Value Object (objet paramètre).
 * Regroupe ce que Revenu et Depense ont en commun (montant, date, description).
 * Au lieu de passer 5 paramètres aux constructeurs, on en passe 3 : plus lisible.
 */
public record DetailsOperation(BigDecimal montant, LocalDate dateOperation, String description) {
}
