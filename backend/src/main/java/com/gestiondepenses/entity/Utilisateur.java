package com.gestiondepenses.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_utilisateur")
    private Long idUtilisateur;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "mot_de_passe_hash", nullable = false)
    private String motDePasseHash;

    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription;

    protected Utilisateur() {
        // Requis par JPA
    }

    public Utilisateur(String nom, String email, String motDePasseHash) {
        this.nom = nom;
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.dateInscription = LocalDate.now();
    }

    public void modifierProfil(String nom, String email) {
        this.nom = nom;
        this.email = email;
    }

    public void changerMotDePasse(String nouveauHash) {
        this.motDePasseHash = nouveauHash;
    }

    public Long getIdUtilisateur() { return idUtilisateur; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getMotDePasseHash() { return motDePasseHash; }
    public LocalDate getDateInscription() { return dateInscription; }
}
