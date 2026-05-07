package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AbonneDao {

    // Ajouter un abonné
    public static void sabonner(String email) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO abonnes (email, active) VALUES (?, TRUE) " +
                "ON DUPLICATE KEY UPDATE active = TRUE"
            );
            ps.setString(1, email);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("Erreur SABONNER : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    // Se désabonner
    public static void desabonner(String email) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE abonnes SET active = FALSE WHERE email = ?"
            );
            ps.setString(1, email);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("Erreur DESABONNER : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    // Liste des abonnés actifs
    public static List<String> getAbonnesActifs() {
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT email FROM abonnes WHERE active = TRUE"
            );
            while (rs.next()) {
                result.add(rs.getString("email"));
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            System.err.println("Erreur SELECT abonnes : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }

    // Vérifier si un email est abonné
    public static boolean estAbonne(String email) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM abonnes WHERE email = ? AND active = TRUE"
            );
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            boolean isAbonne = rs.next() && rs.getInt(1) > 0;
            rs.close();
            ps.close();
            return isAbonne;
        } catch (Exception e) {
            System.err.println("Erreur CHECK abonne : " + e.getMessage());
            return false;
        } finally {
            DataSource.releaseConnection(conn);
        }
    }
}
