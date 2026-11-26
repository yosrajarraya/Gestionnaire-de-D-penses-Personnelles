package com.gestiondepenses.repository;

import com.gestiondepenses.dto.DepenseParCategorieResponse;
import com.gestiondepenses.entity.Depense;
import com.gestiondepenses.entity.OperationFinanciere;
import com.gestiondepenses.entity.Revenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Accès aux revenus ET aux dépenses (les deux héritent de OperationFinanciere).
 * Toutes les requêtes filtrent par utilisateur : un utilisateur ne voit jamais les données d'un autre.
 */
public interface OperationRepository extends JpaRepository<OperationFinanciere, Long> {

    Optional<OperationFinanciere> findByIdOperationAndUtilisateur_IdUtilisateur(Long idOperation,
                                                                                Long idUtilisateur);

    @Query("select r from Revenu r where r.utilisateur.idUtilisateur = :idUtilisateur "
            + "order by r.dateOperation desc, r.idOperation desc")
    List<Revenu> rechercherRevenus(@Param("idUtilisateur") Long idUtilisateur);

    @Query("select d from Depense d where d.utilisateur.idUtilisateur = :idUtilisateur "
            + "order by d.dateOperation desc, d.idOperation desc")
    List<Depense> rechercherDepenses(@Param("idUtilisateur") Long idUtilisateur);

    @Query("select o from OperationFinanciere o where o.utilisateur.idUtilisateur = :idUtilisateur "
            + "and o.dateOperation between :debut and :fin order by o.dateOperation, o.idOperation")
    List<OperationFinanciere> rechercherParPeriode(@Param("idUtilisateur") Long idUtilisateur,
                                                   @Param("debut") LocalDate debut,
                                                   @Param("fin") LocalDate fin);

    /** Retourne null s'il n'y a aucun revenu (le service remplace null par zéro). */
    @Query("select sum(r.montant) from Revenu r where r.utilisateur.idUtilisateur = :idUtilisateur "
            + "and r.dateOperation between :debut and :fin")
    BigDecimal sommeRevenus(@Param("idUtilisateur") Long idUtilisateur,
                            @Param("debut") LocalDate debut,
                            @Param("fin") LocalDate fin);

    @Query("select sum(d.montant) from Depense d where d.utilisateur.idUtilisateur = :idUtilisateur "
            + "and d.dateOperation between :debut and :fin")
    BigDecimal sommeDepenses(@Param("idUtilisateur") Long idUtilisateur,
                             @Param("debut") LocalDate debut,
                             @Param("fin") LocalDate fin);

    @Query("select new com.gestiondepenses.dto.DepenseParCategorieResponse(c.nom, c.couleur, sum(d.montant)) "
            + "from Depense d join d.categorie c "
            + "where d.utilisateur.idUtilisateur = :idUtilisateur and d.dateOperation between :debut and :fin "
            + "group by c.idCategorie, c.nom, c.couleur order by sum(d.montant) desc")
    List<DepenseParCategorieResponse> depensesParCategorie(@Param("idUtilisateur") Long idUtilisateur,
                                                      @Param("debut") LocalDate debut,
                                                      @Param("fin") LocalDate fin);

    @Query("select count(d) from Depense d where d.categorie.idCategorie = :idCategorie")
    long compterDepensesDeLaCategorie(@Param("idCategorie") Long idCategorie);
}
