package com.gestiondepenses.controller;

import com.gestiondepenses.config.AuthInterceptor;
import com.gestiondepenses.dto.ChangerMotDePasseRequest;
import com.gestiondepenses.dto.ProfilRequest;
import com.gestiondepenses.dto.UtilisateurResponse;
import com.gestiondepenses.service.ServiceUtilisateur;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profil")
public class ProfilController {

    private final ServiceUtilisateur serviceUtilisateur;

    public ProfilController(ServiceUtilisateur serviceUtilisateur) {
        this.serviceUtilisateur = serviceUtilisateur;
    }

    @GetMapping
    public UtilisateurResponse obtenir(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur) {
        return serviceUtilisateur.obtenirProfil(idUtilisateur);
    }

    @PutMapping
    public UtilisateurResponse modifier(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
                                        @Valid @RequestBody ProfilRequest requete) {
        return serviceUtilisateur.modifierProfil(idUtilisateur, requete);
    }

    @PutMapping("/mot-de-passe")
    public ResponseEntity<Void> changerMotDePasse(
            @RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
            @Valid @RequestBody ChangerMotDePasseRequest requete) {
        serviceUtilisateur.changerMotDePasse(idUtilisateur, requete);
        return ResponseEntity.noContent().build();
    }
}
