package com.gestiondepenses.controller;

import com.gestiondepenses.config.AuthInterceptor;
import com.gestiondepenses.dto.RapportRequest;
import com.gestiondepenses.dto.RapportResponse;
import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.pattern.strategy.FichierExporte;
import com.gestiondepenses.service.ServiceGenerationRapport;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rapports")
public class RapportController {

    private final ServiceGenerationRapport serviceGenerationRapport;

    public RapportController(ServiceGenerationRapport serviceGenerationRapport) {
        this.serviceGenerationRapport = serviceGenerationRapport;
    }

    @GetMapping
    public List<RapportResponse> lister(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur) {
        return serviceGenerationRapport.listerRapports(idUtilisateur);
    }

    @PostMapping
    public ResponseEntity<RapportResponse> generer(
            @RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
            @Valid @RequestBody RapportRequest requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(serviceGenerationRapport.genererRapport(idUtilisateur, requete));
    }

    /** Télécharge le rapport. Paramètre optionnel "format" : PDF, EXCEL ou CSV. */
    @GetMapping("/{id}/export")
    public ResponseEntity<byte[]> exporter(
            @RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
            @PathVariable Long id,
            @RequestParam(required = false) FormatExport format) {
        FichierExporte fichier = serviceGenerationRapport.exporterRapport(idUtilisateur, id, format);
        String entete = ContentDisposition.attachment().filename(fichier.nomFichier()).build().toString();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, entete)
                .contentType(MediaType.parseMediaType(fichier.typeContenu()))
                .body(fichier.contenu());
    }
}
