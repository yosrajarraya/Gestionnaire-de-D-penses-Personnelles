package com.gestiondepenses.service;

import com.gestiondepenses.dto.DepenseRequest;
import com.gestiondepenses.dto.DepenseResponse;
import com.gestiondepenses.dto.RevenuRequest;
import com.gestiondepenses.dto.RevenuResponse;
import com.gestiondepenses.entity.Categorie;
import com.gestiondepenses.entity.Depense;
import com.gestiondepenses.entity.OperationFinanciere;
import com.gestiondepenses.entity.Revenu;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.mapper.OperationMapper;
import com.gestiondepenses.repository.CategorieRepository;
import com.gestiondepenses.repository.OperationRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Supplier;

/**
 * Responsabilité unique : gérer les opérations financières (revenus et dépenses).
 * Chaque méthode reçoit l'id de l'utilisateur connecté et ne touche que SES données.
 */
@Service
public class ServiceOperation {

    private final OperationRepository operationRepository;
    private final CategorieRepository categorieRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final OperationMapper operationMapper;

    public ServiceOperation(OperationRepository operationRepository,
                            CategorieRepository categorieRepository,
                            UtilisateurRepository utilisateurRepository,
                            OperationMapper operationMapper) {
        this.operationRepository = operationRepository;
        this.categorieRepository = categorieRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.operationMapper = operationMapper;
    }

    // ---------- Revenus ----------

    @Transactional(readOnly = true)
    public List<RevenuResponse> listerRevenus(Long idUtilisateur) {
        return operationRepository.rechercherRevenus(idUtilisateur).stream()
                .map(operationMapper::versResponse)
                .toList();
    }

    @Transactional
    public RevenuResponse ajouterRevenu(Long idUtilisateur, RevenuRequest requete) {
        Utilisateur utilisateur = trouverUtilisateur(idUtilisateur);
        Revenu revenu = new Revenu(requete.versDetails(), utilisateur, requete.source().trim());
        return operationMapper.versResponse(operationRepository.save(revenu));
    }

    @Transactional
    public RevenuResponse modifierRevenu(Long idUtilisateur, Long idOperation, RevenuRequest requete) {
        Revenu revenu = trouverRevenu(idUtilisateur, idOperation);
        revenu.modifierDetails(requete.versDetails());
        revenu.modifierSource(requete.source().trim());
        return operationMapper.versResponse(operationRepository.save(revenu));
    }

    // ---------- Dépenses ----------

    @Transactional(readOnly = true)
    public List<DepenseResponse> listerDepenses(Long idUtilisateur) {
        return operationRepository.rechercherDepenses(idUtilisateur).stream()
                .map(operationMapper::versResponse)
                .toList();
    }

    @Transactional
    public DepenseResponse ajouterDepense(Long idUtilisateur, DepenseRequest requete) {
        Utilisateur utilisateur = trouverUtilisateur(idUtilisateur);
        Categorie categorie = trouverCategorie(idUtilisateur, requete.idCategorie());
        Depense depense = new Depense(requete.versDetails(), utilisateur, categorie);
        return operationMapper.versResponse(operationRepository.save(depense));
    }

    @Transactional
    public DepenseResponse modifierDepense(Long idUtilisateur, Long idOperation, DepenseRequest requete) {
        Depense depense = trouverDepense(idUtilisateur, idOperation);
        depense.modifierDetails(requete.versDetails());
        depense.affecterCategorie(trouverCategorie(idUtilisateur, requete.idCategorie()));
        return operationMapper.versResponse(operationRepository.save(depense));
    }

    // ---------- Suppression (commune aux deux types) ----------

    @Transactional
    public void supprimerOperation(Long idUtilisateur, Long idOperation) {
        OperationFinanciere operation = operationRepository
                .findByIdOperationAndUtilisateur_IdUtilisateur(idOperation, idUtilisateur)
                .orElseThrow(RessourceIntrouvableException::operationIntrouvable);
        operationRepository.delete(operation);
    }

    // ---------- Recherches privées ----------

    private Revenu trouverRevenu(Long idUtilisateur, Long idOperation) {
        return trouverOperationDuType(idUtilisateur, idOperation, Revenu.class,
                RessourceIntrouvableException::revenuIntrouvable);
    }

    private Depense trouverDepense(Long idUtilisateur, Long idOperation) {
        return trouverOperationDuType(idUtilisateur, idOperation, Depense.class,
                RessourceIntrouvableException::depenseIntrouvable);
    }

    /** Cherche une opération de l'utilisateur ET du type voulu (un revenu n'est pas une dépense). */
    private <T extends OperationFinanciere> T trouverOperationDuType(
            Long idUtilisateur, Long idOperation, Class<T> type,
            Supplier<RessourceIntrouvableException> erreurSiAbsente) {
        return operationRepository.findByIdOperationAndUtilisateur_IdUtilisateur(idOperation, idUtilisateur)
                .filter(type::isInstance)
                .map(type::cast)
                .orElseThrow(erreurSiAbsente);
    }

    private Categorie trouverCategorie(Long idUtilisateur, Long idCategorie) {
        return categorieRepository.findByIdCategorieAndUtilisateur_IdUtilisateur(idCategorie, idUtilisateur)
                .orElseThrow(RessourceIntrouvableException::categorieIntrouvable);
    }

    private Utilisateur trouverUtilisateur(Long idUtilisateur) {
        return utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(RessourceIntrouvableException::utilisateurIntrouvable);
    }
}
