package com.gestiondepenses.controller;

import com.gestiondepenses.config.AuthInterceptor;
import com.gestiondepenses.dto.CategorieRequest;
import com.gestiondepenses.dto.CategorieResponse;
import com.gestiondepenses.service.ServiceCategorie;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    private final ServiceCategorie serviceCategorie;

    public CategorieController(ServiceCategorie serviceCategorie) {
        this.serviceCategorie = serviceCategorie;
    }

    @GetMapping
    public List<CategorieResponse> lister(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur) {
        return serviceCategorie.listerCategories(idUtilisateur);
    }

    @PostMapping
    public ResponseEntity<CategorieResponse> creer(
            @RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
            @Valid @RequestBody CategorieRequest requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceCategorie.creerCategorie(idUtilisateur, requete));
    }

    @PutMapping("/{id}")
    public CategorieResponse modifier(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
                                      @PathVariable Long id,
                                      @Valid @RequestBody CategorieRequest requete) {
        return serviceCategorie.modifierCategorie(idUtilisateur, id, requete);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
                                          @PathVariable Long id) {
        serviceCategorie.supprimerCategorie(idUtilisateur, id);
        return ResponseEntity.noContent().build();
    }
}
