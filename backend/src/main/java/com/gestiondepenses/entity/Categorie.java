package com.gestiondepenses.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "categorie")
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categorie")
    private Long idCategorie;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 255)
    private String description;

    @Column(nullable = false, length = 7)
    private String couleur;

    // Une catégorie appartient à un seul utilisateur : c'est ce qui protège les données de chacun
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    protected Categorie() {
        // Requis par JPA
    }

    public Categorie(String nom, String description, String couleur, Utilisateur utilisateur) {
        this.nom = nom;
        this.description = description;
        this.couleur = couleur;
        this.utilisateur = utilisateur;
    }

    public void renommer(String nom) { this.nom = nom; }
    public void modifierDescription(String description) { this.description = description; }
    public void modifierCouleur(String couleur) { this.couleur = couleur; }

    public Long getIdCategorie() { return idCategorie; }
    public String getNom() { return nom; }
    public String getDescription() { return description; }
    public String getCouleur() { return couleur; }
    public Utilisateur getUtilisateur() { return utilisateur; }
}
