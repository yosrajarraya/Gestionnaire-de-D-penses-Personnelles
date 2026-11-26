package com.gestiondepenses.repository;

import com.gestiondepenses.entity.Rapport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RapportRepository extends JpaRepository<Rapport, Long> {

    List<Rapport> findByUtilisateur_IdUtilisateurOrderByDateGenerationDesc(Long idUtilisateur);

    Optional<Rapport> findByIdRapportAndUtilisateur_IdUtilisateur(Long idRapport, Long idUtilisateur);
}
