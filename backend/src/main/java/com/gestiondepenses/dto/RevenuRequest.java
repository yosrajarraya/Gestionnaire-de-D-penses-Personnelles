package com.gestiondepenses.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RevenuRequest(
        @NotNull(message = "Le montant est obligatoire")
        @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0")
        BigDecimal montant,

        @NotNull(message = "La date est obligatoire")
        LocalDate dateOperation,

        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
        String description,

        @NotBlank(message = "La source est obligatoire")
        @Size(max = 100, message = "La source ne doit pas dépasser 100 caractères")
        String source) implements DonneesOperationRequest {
}
