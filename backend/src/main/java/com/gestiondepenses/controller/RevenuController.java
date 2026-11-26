package com.gestiondepenses.controller;

import com.gestiondepenses.config.AuthInterceptor;
import com.gestiondepenses.dto.RevenuRequest;
import com.gestiondepenses.dto.RevenuResponse;
import com.gestiondepenses.service.ServiceOperation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/revenus")
public class RevenuController {

    private final ServiceOperation serviceOperation;

    public RevenuController(ServiceOperation serviceOperation) {
        this.serviceOperation = serviceOperation;
    }

    @GetMapping
    public List<RevenuResponse> lister(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur) {
        return serviceOperation.listerRevenus(idUtilisateur);
    }

    @PostMapping
    public ResponseEntity<RevenuResponse> ajouter(
            @RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
            @Valid @RequestBody RevenuRequest requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceOperation.ajouterRevenu(idUtilisateur, requete));
    }

    @PutMapping("/{id}")
    public RevenuResponse modifier(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
                                   @PathVariable Long id,
                                   @Valid @RequestBody RevenuRequest requete) {
        return serviceOperation.modifierRevenu(idUtilisateur, id, requete);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
                                          @PathVariable Long id) {
        serviceOperation.supprimerOperation(idUtilisateur, id);
        return ResponseEntity.noContent().build();
    }
}
