package com.gestiondepenses.controller;

import com.gestiondepenses.config.JetonStore;
import com.gestiondepenses.dto.AuthResponse;
import com.gestiondepenses.dto.ConnexionRequest;
import com.gestiondepenses.dto.InscriptionRequest;
import com.gestiondepenses.dto.UtilisateurResponse;
import com.gestiondepenses.service.ServiceAuthentification;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final ServiceAuthentification serviceAuthentification;

    public AuthController(ServiceAuthentification serviceAuthentification) {
        this.serviceAuthentification = serviceAuthentification;
    }

    @PostMapping("/inscription")
    public ResponseEntity<UtilisateurResponse> inscrire(@Valid @RequestBody InscriptionRequest requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceAuthentification.inscrire(requete));
    }

    @PostMapping("/connexion")
    public AuthResponse connecter(@Valid @RequestBody ConnexionRequest requete) {
        return serviceAuthentification.connecter(requete);
    }

    @PostMapping("/deconnexion")
    public ResponseEntity<Void> deconnecter(@RequestHeader(HttpHeaders.AUTHORIZATION) String entete) {
        serviceAuthentification.deconnecter(JetonStore.extraireJeton(entete));
        return ResponseEntity.noContent().build();
    }
}
