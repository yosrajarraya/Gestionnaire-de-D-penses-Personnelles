package com.gestiondepenses.mapper;

import com.gestiondepenses.dto.UtilisateurResponse;
import com.gestiondepenses.entity.Utilisateur;
import org.springframework.stereotype.Component;

@Component
public class UtilisateurMapper {

    public UtilisateurResponse versResponse(Utilisateur utilisateur) {
        return new UtilisateurResponse(utilisateur.getIdUtilisateur(), utilisateur.getNom(),
                utilisateur.getEmail(), utilisateur.getDateInscription());
    }
}
