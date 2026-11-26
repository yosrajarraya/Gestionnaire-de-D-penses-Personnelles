package com.gestiondepenses.dto;

import com.gestiondepenses.pattern.valueobject.ResumeFinancier;

import java.util.List;

public record DashboardResponse(String mois,
                                ResumeFinancier resume,
                                List<DepenseParCategorieResponse> depensesParCategorie,
                                List<EvolutionMensuelleResponse> evolution) {
}
