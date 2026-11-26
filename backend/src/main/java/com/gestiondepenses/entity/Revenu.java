package com.gestiondepenses.entity;

import com.gestiondepenses.pattern.valueobject.DetailsOperation;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("REVENU")
public class Revenu extends OperationFinanciere {

    private static final String LIBELLE_TYPE = "Revenu";

    @Column(length = 100)
    private String source;

    protected Revenu() {
        // Requis par JPA
    }

    public Revenu(DetailsOperation details, Utilisateur utilisateur, String source) {
        super(details, utilisateur);
        this.source = source;
    }

    public void modifierSource(String source) { this.source = source; }

    public String getSource() { return source; }

    @Override
    public BigDecimal impactSurSolde() {
        return getMontant();
    }

    @Override
    public String libelleType() {
        return LIBELLE_TYPE;
    }

    @Override
    public String detail() {
        return source;
    }
}
