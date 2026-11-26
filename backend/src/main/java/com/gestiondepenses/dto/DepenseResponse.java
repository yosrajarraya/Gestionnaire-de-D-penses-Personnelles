package com.gestiondepenses.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DepenseResponse(Long idOperation, BigDecimal montant, LocalDate dateOperation,
                              String description, Long idCategorie, String nomCategorie,
                              String couleurCategorie) {
}
