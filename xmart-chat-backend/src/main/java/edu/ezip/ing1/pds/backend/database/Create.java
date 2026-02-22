package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Create {

    private Create() {
    }

    /**
     * Insère une plante dans la table 'plants'
     * PreparedStatement protège contre les injections SQL
     */
    public static void insertPlant(String name, String species) {
        String sql = "INSERT INTO plants (name, species) VALUES (?, ?)";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, species);
            int rows = ps.executeUpdate();
            System.out.println(rows + " plante insérée.");
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            // TOUJOURS remettre la connexion dans le pool
            if (conn != null) {
                DataSource.releaseConnection(conn);
            }
        }
    }

    public static Create createCreate() {
        return new Create();
    }
}
