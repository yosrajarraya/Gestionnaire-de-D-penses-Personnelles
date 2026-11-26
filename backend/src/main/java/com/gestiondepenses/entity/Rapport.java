package com.gestiondepenses.entity;

import com.gestiondepenses.pattern.valueobject.Periode;
import com.gestiondepenses.pattern.valueobject.ResumeFinancier;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rapport")
public class Rapport {

    private static final String PREFIXE_NOM_FICHIER = "rapport_";
    private static final String SEPARATEUR_DATES = "_";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rapport")
    private Long idRapport;

    @Column(name = "date_generation", nullable = false)
    private LocalDateTime dateGeneration;

    /** Nom du fichier SANS extension (l'extension dépend du format d'export choisi). */
    @Column(name = "nom_fichier", nullable = false)
    private String nomFichier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private FormatExport format;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    // Value Objects : stockés dans les colonnes de la table "rapport"
    @Embedded
    private Periode periode;

    @Embedded
    private ResumeFinancier resume;

    /** Lignes détaillées du rapport : renseignées au moment de l'export, non enregistrées en base. */
    @Transient
    private List<OperationFinanciere> operations = new ArrayList<>();

    protected Rapport() {
        // Requis par JPA
    }

    public Rapport(Utilisateur utilisateur, Periode periode, ResumeFinancier resume, FormatExport format) {
        this.utilisateur = utilisateur;
        this.periode = periode;
        this.resume = resume;
        this.format = format;
        this.dateGeneration = LocalDateTime.now();
        this.nomFichier = construireNomFichier(periode);
    }

    private static String construireNomFichier(Periode periode) {
        return PREFIXE_NOM_FICHIER + periode.dateDebut() + SEPARATEUR_DATES + periode.dateFin();
    }

    public Long getIdRapport() { return idRapport; }
    public LocalDateTime getDateGeneration() { return dateGeneration; }
    public String getNomFichier() { return nomFichier; }
    public FormatExport getFormat() { return format; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public Periode getPeriode() { return periode; }
    public ResumeFinancier getResume() { return resume; }
    public List<OperationFinanciere> getOperations() { return operations; }

    public void setOperations(List<OperationFinanciere> operations) {
        this.operations = operations;
    }
}
