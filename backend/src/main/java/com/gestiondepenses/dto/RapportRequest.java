package com.gestiondepenses.dto;

import com.gestiondepenses.entity.FormatExport;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RapportRequest(
        @NotNull(message = "La date de début est obligatoire") LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire") LocalDate dateFin,
        @NotNull(message = "Le format est obligatoire (PDF, EXCEL ou CSV)") FormatExport format) {
}
