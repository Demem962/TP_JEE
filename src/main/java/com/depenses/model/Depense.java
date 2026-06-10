package com.depenses.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Depense {

    public enum MoyenPaiement { CARTE, ESPECES, VIREMENT, AUTRE }

    private int id;
    private BigDecimal montant;
    private LocalDate dateDepense;
    private String description;
    private String lieu;
    private MoyenPaiement moyenPaiement;
    private String pieceJointe;
    private int categorieId;
    private String categorieNom;   // pour l'affichage (jointure)
    private int utilisateurId;
    private LocalDateTime dateCreation;
    private boolean supprime;

    public Depense() {}

    // Getters / Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public LocalDate getDateDepense() { return dateDepense; }
    public void setDateDepense(LocalDate dateDepense) { this.dateDepense = dateDepense; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }

    public MoyenPaiement getMoyenPaiement() { return moyenPaiement; }
    public void setMoyenPaiement(MoyenPaiement moyenPaiement) { this.moyenPaiement = moyenPaiement; }

    public String getPieceJointe() { return pieceJointe; }
    public void setPieceJointe(String pieceJointe) { this.pieceJointe = pieceJointe; }

    public int getCategorieId() { return categorieId; }
    public void setCategorieId(int categorieId) { this.categorieId = categorieId; }

    public String getCategorieNom() { return categorieNom; }
    public void setCategorieNom(String categorieNom) { this.categorieNom = categorieNom; }

    public int getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(int utilisateurId) { this.utilisateurId = utilisateurId; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public boolean isSupprime() { return supprime; }
    public void setSupprime(boolean supprime) { this.supprime = supprime; }
}
