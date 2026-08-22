package edu.ezip.ing1.pds.backend.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AlerteDao {

    private static final Logger logger = LoggerFactory.getLogger(AlerteDao.class);

    public static class Alerte {
        public int id;
        public int capteurId;
        public String message;
        public String dateAlerte;

        public Alerte(int id, int capteurId, String message, String dateAlerte) {
            this.id = id;
            this.capteurId = capteurId;
            this.message = message;
            this.dateAlerte = dateAlerte;
        }
    }

    public static void insert(int capteurId, int parcelleId, String message) {
        String sql = "INSERT INTO alertes (id_capteur, id_parcelle, message) VALUES (?, ?, ?)";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, capteurId);
            stmt.setInt(2, parcelleId);
            stmt.setString(3, message);
            stmt.executeUpdate();
            logger.info("Alerte created for parcelle {}: {}", parcelleId, message);
        } catch (SQLException e) {
            logger.error("Error inserting alerte", e);
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static List<Alerte> selectByParcelle(int parcelleId) {
        List<Alerte> alertes = new ArrayList<>();
        String sql = "SELECT id_alerte, id_capteur, message, date_alerte FROM alertes "
                + "WHERE id_parcelle = ? ORDER BY date_alerte DESC";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, parcelleId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                alertes.add(new Alerte(rs.getInt("id_alerte"), rs.getInt("id_capteur"),
                        rs.getString("message"), rs.getString("date_alerte")));
            }
        } catch (SQLException e) {
            logger.error("Error selecting alertes for parcelle {}", parcelleId, e);
        } finally {
            DataSource.releaseConnection(conn);
        }
        return alertes;
    }

    public static int delete(int alerteId) {
        String sql = "DELETE FROM alertes WHERE id_alerte = ?";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, alerteId);
            int rows = stmt.executeUpdate();
            logger.info("Alerte {} resolved (deleted), {} row(s) affected", alerteId, rows);
            return rows;
        } catch (SQLException e) {
            logger.error("Error deleting alerte {}", alerteId, e);
            return 0;
        } finally {
            DataSource.releaseConnection(conn);
        }
    }
}
