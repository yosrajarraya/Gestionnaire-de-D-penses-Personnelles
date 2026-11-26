package com.gestiondepenses.repository;

import com.gestiondepenses.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    List<Categorie> findByUtilisateur_IdUtilisateurOrderByNomAsc(Long idUtilisateur);

    Optional<Categorie> findByIdCategorieAndUtilisateur_IdUtilisateur(Long idCategorie, Long idUtilisateur);

    boolean existsByUtilisateur_IdUtilisateurAndNomIgnoreCase(Long idUtilisateur, String nom);
}
