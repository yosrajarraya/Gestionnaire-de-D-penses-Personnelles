package com.gestiondepenses.repository;

import com.gestiondepenses.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * PATTERN : Repository. Interface = abstraction : les services ne connaissent pas MySQL.
 * Spring Data génère automatiquement l'implémentation (save, findById, ...).
 */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);
}
