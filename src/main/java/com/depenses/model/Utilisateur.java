package com.depenses.model;

import java.time.LocalDateTime;

public class Utilisateur {

    private int id;
    private String nomAffichage;
    private String email;
    private String motDePasse;
    private String devise;
    private LocalDateTime dateInscription;
    private boolean actif;

    public Utilisateur() {}

    public Utilisateur(String nomAffichage, String email, String motDePasse) {
        this.nomAffichage = nomAffichage;
        this.email = email;
        this.motDePasse = motDePasse;
        this.devise = "CFA";
        this.actif = true;
    }

    // Getters / Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNomAffichage() { return nomAffichage; }
    public void setNomAffichage(String nomAffichage) { this.nomAffichage = nomAffichage; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getDevise() { return devise; }
    public void setDevise(String devise) { this.devise = devise; }

    public LocalDateTime getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDateTime dateInscription) { this.dateInscription = dateInscription; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
