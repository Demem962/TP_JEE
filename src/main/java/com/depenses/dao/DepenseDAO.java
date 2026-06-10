package com.depenses.dao;

import com.depenses.model.Depense;
import com.depenses.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DepenseDAO {

    // -------------------------------------------------------
    //  CRUD
    // -------------------------------------------------------

    public Depense creer(Depense d) throws SQLException {
        String sql = """
            INSERT INTO depense (montant, date_depense, description, lieu, moyen_paiement,
                                 piece_jointe, categorie_id, utilisateur_id)
            VALUES (?,?,?,?,?,?,?,?)
            """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, d);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) d.setId(rs.getInt(1));
            }
        }
        return d;
    }

    public boolean modifier(Depense d) throws SQLException {
        String sql = """
            UPDATE depense SET montant=?, date_depense=?, description=?, lieu=?,
                               moyen_paiement=?, piece_jointe=?, categorie_id=?
            WHERE id=? AND utilisateur_id=? AND supprime=FALSE
            """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, d.getMontant());
            ps.setDate(2, Date.valueOf(d.getDateDepense()));
            ps.setString(3, d.getDescription());
            ps.setString(4, d.getLieu());
            ps.setString(5, d.getMoyenPaiement() != null ? d.getMoyenPaiement().name() : null);
            ps.setString(6, d.getPieceJointe());
            ps.setInt(7, d.getCategorieId());
            ps.setInt(8, d.getId());
            ps.setInt(9, d.getUtilisateurId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Suppression logique. */
    public boolean supprimer(int id, int utilisateurId) throws SQLException {
        String sql = "UPDATE depense SET supprime=TRUE WHERE id=? AND utilisateur_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, utilisateurId);
            return ps.executeUpdate() > 0;
        }
    }

    public Depense trouverParId(int id, int utilisateurId) throws SQLException {
        String sql = """
            SELECT d.*, c.nom AS cat_nom FROM depense d
            JOIN categorie c ON d.categorie_id = c.id
            WHERE d.id=? AND d.utilisateur_id=? AND d.supprime=FALSE
            """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapper(rs);
            }
        }
        return null;
    }

    // -------------------------------------------------------
    //  Lister avec filtres + pagination
    // -------------------------------------------------------

    /**
     * Paramètres de filtre (nullable = ignoré).
     */
    public record FiltreDepense(
        LocalDate debut,
        LocalDate fin,
        Integer categorieId,
        BigDecimal montantMin,
        BigDecimal montantMax,
        String motCle,
        String tri,           // "date" | "montant"
        String ordre,         // "ASC" | "DESC"
        int page,
        int taille
    ) {}

    public List<Depense> lister(int utilisateurId, FiltreDepense f) throws SQLException {
        StringBuilder sb = new StringBuilder("""
            SELECT d.*, c.nom AS cat_nom FROM depense d
            JOIN categorie c ON d.categorie_id = c.id
            WHERE d.utilisateur_id=? AND d.supprime=FALSE
            """);
        List<Object> params = new ArrayList<>();
        params.add(utilisateurId);
        appliquerFiltres(sb, params, f);

        String tri = "date".equals(f.tri()) ? "d.date_depense" : "d.montant";
        String ordre = "ASC".equalsIgnoreCase(f.ordre()) ? "ASC" : "DESC";
        sb.append(" ORDER BY ").append(tri).append(" ").append(ordre);
        sb.append(" LIMIT ? OFFSET ?");
        params.add(f.taille());
        params.add((f.page() - 1) * f.taille());

        return executer(sb.toString(), params);
    }

    public int compter(int utilisateurId, FiltreDepense f) throws SQLException {
        StringBuilder sb = new StringBuilder(
            "SELECT COUNT(*) FROM depense d WHERE d.utilisateur_id=? AND d.supprime=FALSE");
        List<Object> params = new ArrayList<>();
        params.add(utilisateurId);
        appliquerFiltres(sb, params, f);

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = preparer(c, sb.toString(), params);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // -------------------------------------------------------
    //  Analytics
    // -------------------------------------------------------

    /** Total des dépenses entre deux dates. */
    public BigDecimal totalPeriode(int utilisateurId, LocalDate debut, LocalDate fin) throws SQLException {
        String sql = """
            SELECT COALESCE(SUM(montant),0) FROM depense
            WHERE utilisateur_id=? AND supprime=FALSE AND date_depense BETWEEN ? AND ?
            """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, utilisateurId);
            ps.setDate(2, Date.valueOf(debut));
            ps.setDate(3, Date.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    /** Totaux par catégorie entre deux dates. */
    public Map<String, BigDecimal> totalParCategorie(int utilisateurId, LocalDate debut, LocalDate fin) throws SQLException {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        String sql = """
            SELECT c.nom, SUM(d.montant) AS total
            FROM depense d JOIN categorie c ON d.categorie_id=c.id
            WHERE d.utilisateur_id=? AND d.supprime=FALSE AND d.date_depense BETWEEN ? AND ?
            GROUP BY c.nom ORDER BY total DESC
            """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, utilisateurId);
            ps.setDate(2, Date.valueOf(debut));
            ps.setDate(3, Date.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), rs.getBigDecimal(2));
            }
        }
        return map;
    }

    /** Totaux par mois (12 derniers mois). */
    public Map<String, BigDecimal> evolutionMensuelle(int utilisateurId) throws SQLException {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        String sql = """
            SELECT DATE_FORMAT(date_depense,'%Y-%m') AS mois, SUM(montant) AS total
            FROM depense WHERE utilisateur_id=? AND supprime=FALSE
              AND date_depense >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH)
            GROUP BY mois ORDER BY mois
            """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), rs.getBigDecimal(2));
            }
        }
        return map;
    }

    // -------------------------------------------------------
    //  Helpers privés
    // -------------------------------------------------------

    private void appliquerFiltres(StringBuilder sb, List<Object> params, FiltreDepense f) {
        if (f.debut() != null)       { sb.append(" AND d.date_depense >= ?"); params.add(Date.valueOf(f.debut())); }
        if (f.fin() != null)         { sb.append(" AND d.date_depense <= ?"); params.add(Date.valueOf(f.fin())); }
        if (f.categorieId() != null) { sb.append(" AND d.categorie_id = ?"); params.add(f.categorieId()); }
        if (f.montantMin() != null)  { sb.append(" AND d.montant >= ?");     params.add(f.montantMin()); }
        if (f.montantMax() != null)  { sb.append(" AND d.montant <= ?");     params.add(f.montantMax()); }
        if (f.motCle() != null && !f.motCle().isBlank()) {
            sb.append(" AND d.description LIKE ?");
            params.add("%" + f.motCle() + "%");
        }
    }

    private List<Depense> executer(String sql, List<Object> params) throws SQLException {
        List<Depense> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = preparer(c, sql, params);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapper(rs));
        }
        return liste;
    }

    private PreparedStatement preparer(Connection c, String sql, List<Object> params) throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < params.size(); i++) {
            Object p = params.get(i);
            if (p instanceof Integer)    ps.setInt(i + 1, (Integer) p);
            else if (p instanceof BigDecimal) ps.setBigDecimal(i + 1, (BigDecimal) p);
            else if (p instanceof Date)  ps.setDate(i + 1, (Date) p);
            else                         ps.setString(i + 1, p.toString());
        }
        return ps;
    }

    private void remplir(PreparedStatement ps, Depense d) throws SQLException {
        ps.setBigDecimal(1, d.getMontant());
        ps.setDate(2, Date.valueOf(d.getDateDepense()));
        ps.setString(3, d.getDescription());
        ps.setString(4, d.getLieu());
        ps.setString(5, d.getMoyenPaiement() != null ? d.getMoyenPaiement().name() : null);
        ps.setString(6, d.getPieceJointe());
        ps.setInt(7, d.getCategorieId());
        ps.setInt(8, d.getUtilisateurId());
    }

    private Depense mapper(ResultSet rs) throws SQLException {
        Depense d = new Depense();
        d.setId(rs.getInt("id"));
        d.setMontant(rs.getBigDecimal("montant"));
        d.setDateDepense(rs.getDate("date_depense").toLocalDate());
        d.setDescription(rs.getString("description"));
        d.setLieu(rs.getString("lieu"));
        String mp = rs.getString("moyen_paiement");
        if (mp != null) d.setMoyenPaiement(Depense.MoyenPaiement.valueOf(mp));
        d.setPieceJointe(rs.getString("piece_jointe"));
        d.setCategorieId(rs.getInt("categorie_id"));
        d.setUtilisateurId(rs.getInt("utilisateur_id"));
        d.setSupprime(rs.getBoolean("supprime"));
        try { d.setCategorieNom(rs.getString("cat_nom")); } catch (SQLException ignored) {}
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null) d.setDateCreation(ts.toLocalDateTime());
        return d;
    }
}
