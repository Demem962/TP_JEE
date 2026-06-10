package com.depenses.model;

public class Categorie {

    private int id;
    private String nom;
    private int utilisateurId;

    public Categorie() {}

    public Categorie(String nom, int utilisateurId) {
        this.nom = nom;
        this.utilisateurId = utilisateurId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public int getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(int utilisateurId) { this.utilisateurId = utilisateurId; }
}
