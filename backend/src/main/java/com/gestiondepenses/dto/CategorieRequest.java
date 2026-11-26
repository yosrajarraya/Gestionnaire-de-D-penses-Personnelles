package com.gestiondepenses.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategorieRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom,

        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
        String description,

        @NotBlank(message = "La couleur est obligatoire")
        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "La couleur doit être au format #RRGGBB")
        String couleur) {
}
