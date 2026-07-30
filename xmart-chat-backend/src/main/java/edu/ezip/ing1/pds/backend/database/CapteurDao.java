package edu.ezip.ing1.pds.backend.database;

import java.sql.*;

public class CapteurDao {

    // ✅ Rendre la classe interne publique
    public static class Capteur {
        public int id;
        public String type;
        public double seuilMin;
        public double seuilMax;
    }

    public static void insert(int parcelleId, String type, double seuilMin, double seuilMax) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO capteurs (id_parcelle, type, seuil_min, seuil_max) VALUES (?, ?, ?, ?)"
            );
            ps.setInt(1, parcelleId);
            ps.setString(2, type);
            ps.setDouble(3, seuilMin);
            ps.setDouble(4, seuilMax);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("ERROR INSERT capteur: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static Capteur selectByParcelle(int parcelleId) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id_capteur, type, seuil_min, seuil_max FROM capteurs WHERE id_parcelle = ?"
            );
            ps.setInt(1, parcelleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Capteur c = new Capteur();
                c.id = rs.getInt("id_capteur");
                c.type = rs.getString("type");
                c.seuilMin = rs.getDouble("seuil_min");
                c.seuilMax = rs.getDouble("seuil_max");
                rs.close();
                ps.close();
                return c;
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.err.println("ERROR SELECT capteur: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return null;
    }
}