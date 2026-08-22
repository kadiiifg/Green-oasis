package edu.ezip.ing1.pds.backend.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CapteurDao {

    private static final Logger logger = LoggerFactory.getLogger(CapteurDao.class);

    public static class Capteur {
        public int id;
        public String type;
        public double seuilMin;
        public double seuilMax;

        public Capteur(int id, String type, double seuilMin, double seuilMax) {
            this.id = id;
            this.type = type;
            this.seuilMin = seuilMin;
            this.seuilMax = seuilMax;
        }
    }

    public static void insert(int parcelleId, String type, double seuilMin, double seuilMax) {
        String sql = "INSERT INTO capteurs (id_parcelle, type, seuil_min, seuil_max) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, parcelleId);
            stmt.setString(2, type);
            stmt.setDouble(3, seuilMin);
            stmt.setDouble(4, seuilMax);
            stmt.executeUpdate();
            logger.info("Capteur created for parcelle {}", parcelleId);
        } catch (SQLException e) {
            logger.error("Error inserting capteur for parcelle {}", parcelleId, e);
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static Capteur selectByParcelle(int parcelleId) {
        String sql = "SELECT id_capteur, type, seuil_min, seuil_max FROM capteurs WHERE id_parcelle = ?";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, parcelleId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Capteur(rs.getInt("id_capteur"), rs.getString("type"),
                        rs.getDouble("seuil_min"), rs.getDouble("seuil_max"));
            }
            return null;
        } catch (SQLException e) {
            logger.error("Error selecting capteur for parcelle {}", parcelleId, e);
            return null;
        } finally {
            DataSource.releaseConnection(conn);
        }
    }
}
