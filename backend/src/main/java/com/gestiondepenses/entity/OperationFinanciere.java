package com.gestiondepenses.entity;

import com.gestiondepenses.pattern.valueobject.DetailsOperation;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Classe abstraite mère de Revenu et Depense (héritage JPA : une seule table "operation_financiere").
 * SOLID (Liskov) : partout où l'on attend une OperationFinanciere, on peut passer un Revenu ou une Depense.
 */
@Entity
@Table(name = "operation_financiere")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type_operation", length = 10)
public abstract class OperationFinanciere {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_operation")
    private Long idOperation;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(name = "date_operation", nullable = false)
    private LocalDate dateOperation;

    @Column(length = 255)
    private String description;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    protected OperationFinanciere() {
        // Requis par JPA
    }

    protected OperationFinanciere(DetailsOperation details, Utilisateur utilisateur) {
        this.montant = details.montant();
        this.dateOperation = details.dateOperation();
        this.description = details.description();
        this.utilisateur = utilisateur;
    }

    /** Remplace d'un coup les trois informations communes (montant, date, description). */
    public void modifierDetails(DetailsOperation details) {
        modifierMontant(details.montant());
        modifierDate(details.dateOperation());
        modifierDescription(details.description());
    }

    public void modifierMontant(BigDecimal montant) { this.montant = montant; }
    public void modifierDate(LocalDate date) { this.dateOperation = date; }
    public void modifierDescription(String description) { this.description = description; }

    /** Effet de l'opération sur le solde : positif pour un revenu, négatif pour une dépense. */
    public abstract BigDecimal impactSurSolde();

    /** Libellé du type d'opération ("Revenu" ou "Dépense"), utilisé dans les exports. */
    public abstract String libelleType();

    /** Détail propre au type : la source d'un revenu ou la catégorie d'une dépense. */
    public abstract String detail();

    public Long getIdOperation() { return idOperation; }
    public BigDecimal getMontant() { return montant; }
    public LocalDate getDateOperation() { return dateOperation; }
    public String getDescription() { return description; }
    public Utilisateur getUtilisateur() { return utilisateur; }
}
