-- =====================================================================
-- Gestionnaire de dépenses personnelles : création de la base MySQL
-- Ce script est OPTIONNEL : Hibernate crée aussi les tables automatiquement
-- (spring.jpa.hibernate.ddl-auto=update). Il sert à documenter la structure
-- et à créer la base à la main si vous le souhaitez.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS gestion_depenses
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_depenses;

-- ---------- Utilisateur ----------
CREATE TABLE IF NOT EXISTS utilisateur (
    id_utilisateur    BIGINT        NOT NULL AUTO_INCREMENT,
    nom               VARCHAR(100)  NOT NULL,
    email             VARCHAR(150)  NOT NULL,
    mot_de_passe_hash VARCHAR(255)  NOT NULL,
    date_inscription  DATE          NOT NULL,
    PRIMARY KEY (id_utilisateur),
    UNIQUE KEY uk_utilisateur_email (email)
) ENGINE = InnoDB;

-- ---------- Categorie (un utilisateur crée plusieurs catégories) ----------
CREATE TABLE IF NOT EXISTS categorie (
    id_categorie   BIGINT        NOT NULL AUTO_INCREMENT,
    nom            VARCHAR(100)  NOT NULL,
    description    VARCHAR(255)  NULL,
    couleur        VARCHAR(7)    NOT NULL,
    id_utilisateur BIGINT        NOT NULL,
    PRIMARY KEY (id_categorie),
    CONSTRAINT fk_categorie_utilisateur FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur (id_utilisateur) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------- OperationFinanciere (Revenu + Depense dans UNE table) ----------
-- type_operation vaut 'REVENU' ou 'DEPENSE'.
-- source n'est renseignée que pour un revenu ; id_categorie que pour une dépense.
CREATE TABLE IF NOT EXISTS operation_financiere (
    id_operation    BIGINT         NOT NULL AUTO_INCREMENT,
    type_operation  VARCHAR(10)    NOT NULL,
    montant         DECIMAL(12, 2) NOT NULL,
    date_operation  DATE           NOT NULL,
    description     VARCHAR(255)   NULL,
    source          VARCHAR(100)   NULL,
    id_categorie    BIGINT         NULL,
    id_utilisateur  BIGINT         NOT NULL,
    PRIMARY KEY (id_operation),
    CONSTRAINT fk_operation_utilisateur FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur (id_utilisateur) ON DELETE CASCADE,
    CONSTRAINT fk_operation_categorie FOREIGN KEY (id_categorie)
        REFERENCES categorie (id_categorie),
    INDEX idx_operation_utilisateur_date (id_utilisateur, date_operation)
) ENGINE = InnoDB;

-- ---------- Rapport (avec ses Value Objects Periode et ResumeFinancier) ----------
CREATE TABLE IF NOT EXISTS rapport (
    id_rapport       BIGINT         NOT NULL AUTO_INCREMENT,
    date_generation  DATETIME(6)    NOT NULL,
    nom_fichier      VARCHAR(255)   NOT NULL,
    format           VARCHAR(10)    NOT NULL,
    id_utilisateur   BIGINT         NOT NULL,
    -- Periode
    date_debut       DATE           NOT NULL,
    date_fin         DATE           NOT NULL,
    -- ResumeFinancier
    total_revenus    DECIMAL(12, 2) NOT NULL,
    total_depenses   DECIMAL(12, 2) NOT NULL,
    solde            DECIMAL(12, 2) NOT NULL,
    taux_epargne     DECIMAL(8, 2)  NOT NULL,
    PRIMARY KEY (id_rapport),
    CONSTRAINT fk_rapport_utilisateur FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur (id_utilisateur) ON DELETE CASCADE
) ENGINE = InnoDB;
