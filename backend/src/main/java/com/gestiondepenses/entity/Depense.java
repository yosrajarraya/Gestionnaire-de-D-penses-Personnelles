package com.gestiondepenses.entity;

import com.gestiondepenses.pattern.valueobject.DetailsOperation;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("DEPENSE")
public class Depense extends OperationFinanciere {

    private static final String LIBELLE_TYPE = "Dépense";

    // Une dépense appartient à une seule catégorie
    @ManyToOne
    @JoinColumn(name = "id_categorie")
    private Categorie categorie;

    protected Depense() {
        // Requis par JPA
    }

    public Depense(DetailsOperation details, Utilisateur utilisateur, Categorie categorie) {
        super(details, utilisateur);
        this.categorie = categorie;
    }

    public void affecterCategorie(Categorie categorie) { this.categorie = categorie; }

    public Categorie getCategorie() { return categorie; }

    @Override
    public BigDecimal impactSurSolde() {
        return getMontant().negate();
    }

    @Override
    public String libelleType() {
        return LIBELLE_TYPE;
    }

    @Override
    public String detail() {
        return categorie != null ? categorie.getNom() : "";
    }
}
