package com.depenses.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utilitaire de connexion à la base de données MySQL.
 * Modifiez les constantes DB_USER et DB_PASSWORD selon votre config.
 */
public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/gestion_depenses?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_USER  = "root";       // ← modifier si besoin
    private static final String DB_PASS  = "Oumouba1981";       // ← modifier si besoin

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Driver MySQL introuvable : " + e.getMessage());
        }
    }

    /** Renvoie une nouvelle connexion. L'appelant est responsable de la fermer. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, DB_USER, DB_PASS);
    }

    private DBConnection() {}
}
