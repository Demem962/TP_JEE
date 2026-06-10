package com.depenses.dao;

import com.depenses.model.Utilisateur;
import com.depenses.util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class UtilisateurDAO {

    /** Insère un nouvel utilisateur (mot de passe déjà haché). */
    public Utilisateur creer(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO utilisateur (nom_affichage, email, mot_de_passe, devise) VALUES (?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNomAffichage());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getMotDePasse());
            ps.setString(4, u.getDevise() != null ? u.getDevise() : "CFA");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) u.setId(rs.getInt(1));
            }
        }
        return u;
    }

    /** Recherche par email. */
    public Optional<Utilisateur> trouverParEmail(String email) throws SQLException {
        String sql = "SELECT * FROM utilisateur WHERE email = ? AND actif = TRUE";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapper(rs));
            }
        }
        return Optional.empty();
    }

    /** Recherche par id. */
    public Optional<Utilisateur> trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM utilisateur WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapper(rs));
            }
        }
        return Optional.empty();
    }

    /** Met à jour le profil (nom + devise). */
    public void mettreAJourProfil(int id, String nomAffichage, String devise) throws SQLException {
        String sql = "UPDATE utilisateur SET nom_affichage = ?, devise = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomAffichage);
            ps.setString(2, devise);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    /** Met à jour le mot de passe (déjà haché). */
    public void mettreAJourMotDePasse(int id, String motDePasseHache) throws SQLException {
        String sql = "UPDATE utilisateur SET mot_de_passe = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, motDePasseHache);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Vérifie si l'email est déjà pris. */
    public boolean emailExiste(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateur WHERE email = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Utilisateur mapper(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setNomAffichage(rs.getString("nom_affichage"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setDevise(rs.getString("devise"));
        Timestamp ts = rs.getTimestamp("date_inscription");
        if (ts != null) u.setDateInscription(ts.toLocalDateTime());
        u.setActif(rs.getBoolean("actif"));
        return u;
    }
}
