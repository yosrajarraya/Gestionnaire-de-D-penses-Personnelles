package com.gestiondepenses.mapper;

import com.gestiondepenses.dto.DepenseResponse;
import com.gestiondepenses.dto.RevenuResponse;
import com.gestiondepenses.entity.Categorie;
import com.gestiondepenses.entity.Depense;
import com.gestiondepenses.entity.Revenu;
import org.springframework.stereotype.Component;

@Component
public class OperationMapper {

    public RevenuResponse versResponse(Revenu revenu) {
        return new RevenuResponse(revenu.getIdOperation(), revenu.getMontant(), revenu.getDateOperation(),
                revenu.getDescription(), revenu.getSource());
    }

    public DepenseResponse versResponse(Depense depense) {
        Categorie categorie = depense.getCategorie();
        return new DepenseResponse(depense.getIdOperation(), depense.getMontant(), depense.getDateOperation(),
                depense.getDescription(),
                categorie != null ? categorie.getIdCategorie() : null,
                categorie != null ? categorie.getNom() : null,
                categorie != null ? categorie.getCouleur() : null);
    }
}
