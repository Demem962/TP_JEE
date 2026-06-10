package com.depenses.dao;

import com.depenses.model.Categorie;
import com.depenses.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {

    public Categorie creer(Categorie cat) throws SQLException {
        String sql = "INSERT INTO categorie (nom, utilisateur_id) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cat.getNom());
            ps.setInt(2, cat.getUtilisateurId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) cat.setId(rs.getInt(1));
            }
        }
        return cat;
    }

    public List<Categorie> listerParUtilisateur(int utilisateurId) throws SQLException {
        List<Categorie> liste = new ArrayList<>();
        String sql = "SELECT * FROM categorie WHERE utilisateur_id = ? ORDER BY nom";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            }
        }
        return liste;
    }

    public void renommer(int id, int utilisateurId, String nouveauNom) throws SQLException {
        String sql = "UPDATE categorie SET nom = ? WHERE id = ? AND utilisateur_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nouveauNom);
            ps.setInt(2, id);
            ps.setInt(3, utilisateurId);
            ps.executeUpdate();
        }
    }

    /** Retourne true si des dépenses existent pour cette catégorie. */
    public boolean estUtilisee(int categorieId, int utilisateurId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM depense WHERE categorie_id = ? AND utilisateur_id = ? AND supprime = FALSE";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, categorieId);
            ps.setInt(2, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Supprime la catégorie (uniquement si elle appartient à l'utilisateur). */
    public boolean supprimer(int id, int utilisateurId) throws SQLException {
        String sql = "DELETE FROM categorie WHERE id = ? AND utilisateur_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, utilisateurId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Reclasse toutes les dépenses d'une catégorie vers une autre. */
    public void reclasser(int ancienId, int nouveauId, int utilisateurId) throws SQLException {
        String sql = "UPDATE depense SET categorie_id = ? WHERE categorie_id = ? AND utilisateur_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, nouveauId);
            ps.setInt(2, ancienId);
            ps.setInt(3, utilisateurId);
            ps.executeUpdate();
        }
    }

    public boolean appartientA(int categorieId, int utilisateurId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM categorie WHERE id = ? AND utilisateur_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, categorieId);
            ps.setInt(2, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Crée les 7 catégories par défaut via la procédure stockée. */
    public void creerDefaut(int utilisateurId) throws SQLException {
        String sql = "CALL creer_categories_defaut(?)";
        try (Connection c = DBConnection.getConnection();
             CallableStatement cs = c.prepareCall(sql)) {
            cs.setInt(1, utilisateurId);
            cs.execute();
        }
    }

    private Categorie mapper(ResultSet rs) throws SQLException {
        Categorie cat = new Categorie();
        cat.setId(rs.getInt("id"));
        cat.setNom(rs.getString("nom"));
        cat.setUtilisateurId(rs.getInt("utilisateur_id"));
        return cat;
    }
}
