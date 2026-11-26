package com.gestiondepenses.controller;

import com.gestiondepenses.config.AuthInterceptor;
import com.gestiondepenses.dto.DepenseRequest;
import com.gestiondepenses.dto.DepenseResponse;
import com.gestiondepenses.service.ServiceOperation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/depenses")
public class DepenseController {

    private final ServiceOperation serviceOperation;

    public DepenseController(ServiceOperation serviceOperation) {
        this.serviceOperation = serviceOperation;
    }

    @GetMapping
    public List<DepenseResponse> lister(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur) {
        return serviceOperation.listerDepenses(idUtilisateur);
    }

    @PostMapping
    public ResponseEntity<DepenseResponse> ajouter(
            @RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
            @Valid @RequestBody DepenseRequest requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceOperation.ajouterDepense(idUtilisateur, requete));
    }

    @PutMapping("/{id}")
    public DepenseResponse modifier(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
                                    @PathVariable Long id,
                                    @Valid @RequestBody DepenseRequest requete) {
        return serviceOperation.modifierDepense(idUtilisateur, id, requete);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
                                          @PathVariable Long id) {
        serviceOperation.supprimerOperation(idUtilisateur, id);
        return ResponseEntity.noContent().build();
    }
}
