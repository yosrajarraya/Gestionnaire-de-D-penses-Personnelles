package com.gestiondepenses.dto;

import java.math.BigDecimal;

/** Revenus et dépenses d'un mois (format "AAAA-MM") : sert aux graphiques d'évolution. */
public record EvolutionMensuelleResponse(String mois, BigDecimal revenus, BigDecimal depenses) {
}
