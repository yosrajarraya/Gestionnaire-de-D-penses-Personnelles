package com.gestiondepenses.service;

import com.gestiondepenses.dto.CategorieRequest;
import com.gestiondepenses.dto.CategorieResponse;
import com.gestiondepenses.entity.Categorie;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.ConflitException;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.mapper.CategorieMapper;
import com.gestiondepenses.repository.CategorieRepository;
import com.gestiondepenses.repository.OperationRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Responsabilité unique : la gestion des catégories d'un utilisateur. */
@Service
public class ServiceCategorie {

    /** Catégorie offerte à chaque nouvel utilisateur. */
    private record ModeleCategorie(String nom, String description, String couleur) {
    }

    private static final List<ModeleCategorie> CATEGORIES_PAR_DEFAUT = List.of(
            new ModeleCategorie("Alimentation", "Courses et repas", "#198754"),
            new ModeleCategorie("Transport", "Bus, taxi, carburant", "#0d6efd"),
            new ModeleCategorie("Logement", "Loyer et factures", "#6f42c1"),
            new ModeleCategorie("Loisirs", "Sorties et divertissements", "#fd7e14"),
            new ModeleCategorie("Santé", "Médecin et pharmacie", "#dc3545"));

    private final CategorieRepository categorieRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final OperationRepository operationRepository;
    private final CategorieMapper categorieMapper;

    public ServiceCategorie(CategorieRepository categorieRepository,
                            UtilisateurRepository utilisateurRepository,
                            OperationRepository operationRepository,
                            CategorieMapper categorieMapper) {
        this.categorieRepository = categorieRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.operationRepository = operationRepository;
        this.categorieMapper = categorieMapper;
    }

    @Transactional(readOnly = true)
    public List<CategorieResponse> listerCategories(Long idUtilisateur) {
        return categorieRepository.findByUtilisateur_IdUtilisateurOrderByNomAsc(idUtilisateur).stream()
                .map(categorieMapper::versResponse)
                .toList();
    }

    @Transactional
    public CategorieResponse creerCategorie(Long idUtilisateur, CategorieRequest requete) {
        Utilisateur utilisateur = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(RessourceIntrouvableException::utilisateurIntrouvable);
        refuserNomDejaPris(idUtilisateur, requete.nom());

        Categorie categorie = new Categorie(requete.nom().trim(), requete.description(),
                requete.couleur(), utilisateur);
        return categorieMapper.versResponse(categorieRepository.save(categorie));
    }

    @Transactional
    public CategorieResponse modifierCategorie(Long idUtilisateur, Long idCategorie, CategorieRequest requete) {
        Categorie categorie = trouverCategorie(idUtilisateur, idCategorie);
        if (changeDeNom(categorie, requete.nom())) {
            refuserNomDejaPris(idUtilisateur, requete.nom());
        }
        categorie.renommer(requete.nom().trim());
        categorie.modifierDescription(requete.description());
        categorie.modifierCouleur(requete.couleur());
        return categorieMapper.versResponse(categorieRepository.save(categorie));
    }

    @Transactional
    public void supprimerCategorie(Long idUtilisateur, Long idCategorie) {
        Categorie categorie = trouverCategorie(idUtilisateur, idCategorie);
        if (operationRepository.compterDepensesDeLaCategorie(idCategorie) > 0) {
            throw ConflitException.categorieContientDesDepenses();
        }
        categorieRepository.delete(categorie);
    }

    @Transactional
    public void creerCategoriesParDefaut(Utilisateur utilisateur) {
        CATEGORIES_PAR_DEFAUT.forEach(modele -> categorieRepository.save(
                new Categorie(modele.nom(), modele.description(), modele.couleur(), utilisateur)));
    }

    private Categorie trouverCategorie(Long idUtilisateur, Long idCategorie) {
        return categorieRepository.findByIdCategorieAndUtilisateur_IdUtilisateur(idCategorie, idUtilisateur)
                .orElseThrow(RessourceIntrouvableException::categorieIntrouvable);
    }

    private boolean changeDeNom(Categorie categorie, String nouveauNom) {
        return !categorie.getNom().equalsIgnoreCase(nouveauNom.trim());
    }

    private void refuserNomDejaPris(Long idUtilisateur, String nom) {
        if (categorieRepository.existsByUtilisateur_IdUtilisateurAndNomIgnoreCase(idUtilisateur, nom.trim())) {
            throw ConflitException.nomCategorieDejaPris();
        }
    }
}
