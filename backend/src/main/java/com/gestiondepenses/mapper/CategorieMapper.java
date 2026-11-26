package com.gestiondepenses.mapper;

import com.gestiondepenses.dto.CategorieResponse;
import com.gestiondepenses.entity.Categorie;
import org.springframework.stereotype.Component;

@Component
public class CategorieMapper {

    public CategorieResponse versResponse(Categorie categorie) {
        return new CategorieResponse(categorie.getIdCategorie(), categorie.getNom(),
                categorie.getDescription(), categorie.getCouleur());
    }
}
