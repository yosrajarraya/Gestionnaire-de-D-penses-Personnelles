package com.gestiondepenses.service;

import com.gestiondepenses.dto.DashboardResponse;
import com.gestiondepenses.dto.DepenseParCategorieResponse;
import com.gestiondepenses.dto.EvolutionMensuelleResponse;
import com.gestiondepenses.entity.OperationFinanciere;
import com.gestiondepenses.exception.DonneeInvalideException;
import com.gestiondepenses.pattern.valueobject.Periode;
import com.gestiondepenses.pattern.valueobject.ResumeFinancier;
import com.gestiondepenses.repository.OperationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Responsabilité unique : tous les calculs financiers (totaux, solde, tableau de bord). */
@Service
public class ServiceAnalyseFinanciere {

    private static final int NOMBRE_MOIS_EVOLUTION = 6;

    private final OperationRepository operationRepository;

    public ServiceAnalyseFinanciere(OperationRepository operationRepository) {
        this.operationRepository = operationRepository;
    }

    /**
     * Calcule le résumé d'une liste d'opérations.
     * SOLID (Liskov) : on ne se demande pas si c'est un Revenu ou une Dépense,
     * on utilise seulement impactSurSolde() : positif = revenu, négatif = dépense.
     */
    public ResumeFinancier calculerResume(List<OperationFinanciere> operations) {
        BigDecimal totalRevenus = BigDecimal.ZERO;
        BigDecimal totalDepenses = BigDecimal.ZERO;
        for (OperationFinanciere operation : operations) {
            BigDecimal impact = operation.impactSurSolde();
            if (impact.signum() > 0) {
                totalRevenus = totalRevenus.add(impact);
            } else {
                totalDepenses = totalDepenses.add(impact.negate());
            }
        }
        return ResumeFinancier.de(totalRevenus, totalDepenses);
    }

    /** Résumé d'une période, calculé directement par la base de données (plus rapide). */
    @Transactional(readOnly = true)
    public ResumeFinancier calculerResumePeriode(Long idUtilisateur, Periode periode) {
        BigDecimal revenus = zeroSiNull(operationRepository.sommeRevenus(
                idUtilisateur, periode.dateDebut(), periode.dateFin()));
        BigDecimal depenses = zeroSiNull(operationRepository.sommeDepenses(
                idUtilisateur, periode.dateDebut(), periode.dateFin()));
        return ResumeFinancier.de(revenus, depenses);
    }

    /** Données du dashboard : résumé du mois, dépenses par catégorie et évolution sur 6 mois. */
    @Transactional(readOnly = true)
    public DashboardResponse construireTableauDeBord(Long idUtilisateur, String moisTexte) {
        YearMonth mois = lireMois(moisTexte);
        Periode periodeDuMois = Periode.duMois(mois);

        ResumeFinancier resume = calculerResumePeriode(idUtilisateur, periodeDuMois);
        List<DepenseParCategorieResponse> parCategorie = operationRepository.depensesParCategorie(
                idUtilisateur, periodeDuMois.dateDebut(), periodeDuMois.dateFin());

        return new DashboardResponse(mois.toString(), resume, parCategorie,
                calculerEvolution(idUtilisateur, mois));
    }

    private List<EvolutionMensuelleResponse> calculerEvolution(Long idUtilisateur, YearMonth moisFinal) {
        List<EvolutionMensuelleResponse> evolution = new ArrayList<>();
        for (int decalage = NOMBRE_MOIS_EVOLUTION - 1; decalage >= 0; decalage--) {
            YearMonth mois = moisFinal.minusMonths(decalage);
            ResumeFinancier resume = calculerResumePeriode(idUtilisateur, Periode.duMois(mois));
            evolution.add(new EvolutionMensuelleResponse(mois.toString(), resume.totalRevenus(), resume.totalDepenses()));
        }
        return evolution;
    }

    private YearMonth lireMois(String moisTexte) {
        if (moisTexte == null || moisTexte.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(moisTexte);
        } catch (DateTimeParseException e) {
            throw DonneeInvalideException.moisInvalide();
        }
    }

    private BigDecimal zeroSiNull(BigDecimal valeur) {
        return valeur == null ? BigDecimal.ZERO : valeur;
    }
}
