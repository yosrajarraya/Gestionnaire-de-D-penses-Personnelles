package com.gestiondepenses.mapper;

import com.gestiondepenses.dto.RapportResponse;
import com.gestiondepenses.entity.Rapport;
import org.springframework.stereotype.Component;

@Component
public class RapportMapper {

    public RapportResponse versResponse(Rapport rapport) {
        return new RapportResponse(rapport.getIdRapport(), rapport.getDateGeneration(),
                rapport.getNomFichier(), rapport.getFormat(),
                rapport.getPeriode().dateDebut(), rapport.getPeriode().dateFin(), rapport.getResume());
    }
}
