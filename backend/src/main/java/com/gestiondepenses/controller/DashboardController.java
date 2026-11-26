package com.gestiondepenses.controller;

import com.gestiondepenses.config.AuthInterceptor;
import com.gestiondepenses.dto.DashboardResponse;
import com.gestiondepenses.service.ServiceAnalyseFinanciere;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final ServiceAnalyseFinanciere serviceAnalyseFinanciere;

    public DashboardController(ServiceAnalyseFinanciere serviceAnalyseFinanciere) {
        this.serviceAnalyseFinanciere = serviceAnalyseFinanciere;
    }

    /** Paramètre optionnel "mois" au format AAAA-MM (par défaut : le mois en cours). */
    @GetMapping
    public DashboardResponse obtenir(@RequestAttribute(AuthInterceptor.ATTRIBUT_ID_UTILISATEUR) Long idUtilisateur,
                                     @RequestParam(required = false) String mois) {
        return serviceAnalyseFinanciere.construireTableauDeBord(idUtilisateur, mois);
    }
}
