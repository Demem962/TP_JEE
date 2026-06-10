-- ============================================================
-- Script de création de la base de données
-- Gestion des Dépenses Personnelles
-- À exécuter dans MySQL Workbench
-- ============================================================

CREATE DATABASE IF NOT EXISTS gestion_depenses
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_depenses;

-- Table Utilisateur
CREATE TABLE IF NOT EXISTS utilisateur (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nom_affichage VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    devise      VARCHAR(10) NOT NULL DEFAULT 'CFA',
    date_inscription DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actif       BOOLEAN NOT NULL DEFAULT TRUE
);

-- Table Categorie
CREATE TABLE IF NOT EXISTS categorie (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    utilisateur_id INT NOT NULL,
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id) ON DELETE CASCADE,
    UNIQUE KEY unique_cat_user (nom, utilisateur_id)
);

-- Table Depense
CREATE TABLE IF NOT EXISTS depense (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    montant         DECIMAL(15, 2) NOT NULL,
    date_depense    DATE NOT NULL,
    description     VARCHAR(500) NOT NULL,
    lieu            VARCHAR(200),
    moyen_paiement  ENUM('CARTE', 'ESPECES', 'VIREMENT', 'AUTRE') DEFAULT 'CARTE',
    piece_jointe    VARCHAR(500),
    categorie_id    INT NOT NULL,
    utilisateur_id  INT NOT NULL,
    date_creation   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    supprime        BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (categorie_id) REFERENCES categorie(id),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id) ON DELETE CASCADE
);

-- Index pour performances
CREATE INDEX idx_depense_utilisateur ON depense(utilisateur_id);
CREATE INDEX idx_depense_date ON depense(date_depense);
CREATE INDEX idx_depense_categorie ON depense(categorie_id);

-- ============================================================
-- Procédure : créer les catégories par défaut pour un utilisateur
-- ============================================================
DELIMITER $$
CREATE PROCEDURE creer_categories_defaut(IN p_user_id INT)
BEGIN
    INSERT INTO categorie (nom, utilisateur_id) VALUES
        ('Transport', p_user_id),
        ('Nourriture', p_user_id),
        ('Loyer', p_user_id),
        ('Divertissement', p_user_id),
        ('Santé', p_user_id),
        ('Shopping', p_user_id),
        ('Autres', p_user_id);
END$$
DELIMITER ;

SELECT 'Base de données créée avec succès !' AS message;
