package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CapteurDao {

    // YAHYA — SELECT capteurs d'une parcelle
    public static List<String> selectByParcelle(int idParcelle) {
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT c.id_capteur, c.reference, c.type, c.modele, c.activite, " +
                            "       s.valeur_min, s.valeur_max " +
                            "FROM capteurs c " +
                            "LEFT JOIN seuil s ON s.id_capteur = c.id_capteur " +
                            "WHERE c.id_parcelle = ?");
            ps.setInt(1, idParcelle);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.add(rs.getInt("id_capteur")
                        + "|" + rs.getString("reference")
                        + "|" + rs.getString("type")
                        + "|" + rs.getString("modele")
                        + "|" + rs.getBoolean("activite")
                        + "|" + rs.getDouble("valeur_min")
                        + "|" + rs.getDouble("valeur_max"));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.err.println("Erreur SELECT capteurs : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }

    // YAHYA — SELECT tous les capteurs (admin dashboard)
    public static int countActifs() {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) AS nb FROM capteurs WHERE activite = true");
            if (rs.next()) {
                int nb = rs.getInt("nb");
                rs.close();
                stmt.close();
                return nb;
            }
        } catch (Exception e) {
            System.err.println("Erreur COUNT capteurs : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return 0;
    }

    // ILYAS — UPDATE seuil d'un capteur (admin)
    public static int updateSeuil(int idCapteur, double min, double max) {
        int lignes = 0;
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE seuil SET valeur_min = ?, valeur_max = ? WHERE id_capteur = ?");
            ps.setDouble(1, min);
            ps.setDouble(2, max);
            ps.setInt(3, idCapteur);
            lignes = ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("Erreur UPDATE seuil : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return lignes;
    }
}