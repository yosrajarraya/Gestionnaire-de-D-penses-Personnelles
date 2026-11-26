package com.gestiondepenses.service;

import com.gestiondepenses.dto.RapportRequest;
import com.gestiondepenses.dto.RapportResponse;
import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.entity.Rapport;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.DonneeInvalideException;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.mapper.RapportMapper;
import com.gestiondepenses.pattern.builder.RapportBuilder;
import com.gestiondepenses.pattern.factory.ExportateurFactory;
import com.gestiondepenses.pattern.strategy.FichierExporte;
import com.gestiondepenses.pattern.valueobject.Periode;
import com.gestiondepenses.pattern.valueobject.ResumeFinancier;
import com.gestiondepenses.repository.OperationRepository;
import com.gestiondepenses.repository.RapportRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Responsabilité unique : créer des rapports et les exporter.
 * Utilise le Builder (construction du rapport), la Factory (choix de l'exportateur)
 * et la Strategy (export dans le format choisi).
 */
@Service
public class ServiceGenerationRapport {

    private final RapportRepository rapportRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final OperationRepository operationRepository;
    private final ServiceAnalyseFinanciere serviceAnalyseFinanciere;
    private final ExportateurFactory exportateurFactory;
    private final RapportMapper rapportMapper;

    public ServiceGenerationRapport(RapportRepository rapportRepository,
                                    UtilisateurRepository utilisateurRepository,
                                    OperationRepository operationRepository,
                                    ServiceAnalyseFinanciere serviceAnalyseFinanciere,
                                    ExportateurFactory exportateurFactory,
                                    RapportMapper rapportMapper) {
        this.rapportRepository = rapportRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.operationRepository = operationRepository;
        this.serviceAnalyseFinanciere = serviceAnalyseFinanciere;
        this.exportateurFactory = exportateurFactory;
        this.rapportMapper = rapportMapper;
    }

    @Transactional
    public RapportResponse genererRapport(Long idUtilisateur, RapportRequest requete) {
        Utilisateur utilisateur = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(RessourceIntrouvableException::utilisateurIntrouvable);
        Periode periode = creerPeriode(requete);
        ResumeFinancier resume = serviceAnalyseFinanciere.calculerResumePeriode(idUtilisateur, periode);

        Rapport rapport = new RapportBuilder()
                .pourUtilisateur(utilisateur)
                .surPeriode(periode)
                .avecResume(resume)
                .auFormat(requete.format())
                .build();

        return rapportMapper.versResponse(rapportRepository.save(rapport));
    }

    @Transactional(readOnly = true)
    public List<RapportResponse> listerRapports(Long idUtilisateur) {
        return rapportRepository.findByUtilisateur_IdUtilisateurOrderByDateGenerationDesc(idUtilisateur)
                .stream()
                .map(rapportMapper::versResponse)
                .toList();
    }

    /** Exporte un rapport existant. Si "format" est null, on utilise le format choisi à la création. */
    @Transactional(readOnly = true)
    public FichierExporte exporterRapport(Long idUtilisateur, Long idRapport, FormatExport format) {
        Rapport rapport = rapportRepository.findByIdRapportAndUtilisateur_IdUtilisateur(idRapport, idUtilisateur)
                .orElseThrow(RessourceIntrouvableException::rapportIntrouvable);

        rapport.setOperations(operationRepository.rechercherParPeriode(idUtilisateur,
                rapport.getPeriode().dateDebut(), rapport.getPeriode().dateFin()));

        FormatExport formatChoisi = format != null ? format : rapport.getFormat();
        return exportateurFactory.creer(formatChoisi).exporter(rapport);
    }

    private Periode creerPeriode(RapportRequest requete) {
        try {
            return new Periode(requete.dateDebut(), requete.dateFin());
        } catch (IllegalArgumentException e) {
            throw new DonneeInvalideException(e.getMessage());
        }
    }
}
