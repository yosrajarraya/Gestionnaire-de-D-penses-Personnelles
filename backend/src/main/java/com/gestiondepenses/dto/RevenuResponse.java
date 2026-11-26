package com.gestiondepenses.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RevenuResponse(Long idOperation, BigDecimal montant, LocalDate dateOperation,
                             String description, String source) {
}
