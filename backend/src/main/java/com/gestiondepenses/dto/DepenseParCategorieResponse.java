package com.gestiondepenses.dto;

import java.math.BigDecimal;

/** Total des dépenses d'une catégorie (utilisé pour le graphique en anneau du dashboard). */
public record DepenseParCategorieResponse(String categorie, String couleur, BigDecimal total) {
}
