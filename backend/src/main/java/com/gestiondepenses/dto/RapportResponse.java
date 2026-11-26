package com.gestiondepenses.dto;

import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.pattern.valueobject.ResumeFinancier;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RapportResponse(Long idRapport, LocalDateTime dateGeneration, String nomFichier,
                              FormatExport format, LocalDate dateDebut, LocalDate dateFin,
                              ResumeFinancier resume) {
}
