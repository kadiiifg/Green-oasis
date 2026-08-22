package edu.ezip.ing1.pds.backend.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ParcelleDao {

    private static final Logger logger = LoggerFactory.getLogger(ParcelleDao.class);

    public static List<String> selectByUser(int userId) {
        List<String> parcelles = new ArrayList<>();
        String sql = "SELECT id_parcelle, nom, surface, type_sol, adresse FROM parcelles WHERE id_user = ?";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                parcelles.add(rs.getInt("id_parcelle") + "|" + rs.getString("nom") + "|"
                        + rs.getDouble("surface") + "|" + rs.getString("type_sol") + "|"
                        + rs.getString("adresse"));
            }
        } catch (SQLException e) {
            logger.error("Error selecting parcelles for user {}", userId, e);
        } finally {
            DataSource.releaseConnection(conn);
        }
        return parcelles;
    }

    public static String detail(int parcelleId) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();

            // Parcelle info
            String sql = "SELECT nom, surface, type_sol, adresse FROM parcelles WHERE id_parcelle = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, parcelleId);
            ResultSet rs = stmt.executeQuery();
            if (!rs.next()) {
                return null;
            }
            String nom = rs.getString("nom");
            double surface = rs.getDouble("surface");
            String typeSol = rs.getString("type_sol");
            String adresse = rs.getString("adresse");

            // Plants of the parcelle
            String plantesSql = "SELECT p.id_plante, p.nom, p.espece FROM plantes p "
                    + "JOIN parcelle_plantes pp ON p.id_plante = pp.id_plante WHERE pp.id_parcelle = ?";
            PreparedStatement plantesStmt = conn.prepareStatement(plantesSql);
            plantesStmt.setInt(1, parcelleId);
            ResultSet plantesRs = plantesStmt.executeQuery();
            StringBuilder plantesJson = new StringBuilder("[");
            boolean first = true;
            while (plantesRs.next()) {
                if (!first) plantesJson.append(",");
                plantesJson.append("{\"id\":").append(plantesRs.getInt("id_plante"))
                        .append(",\"nom\":\"").append(escape(plantesRs.getString("nom")))
                        .append("\",\"espece\":\"").append(escape(plantesRs.getString("espece")))
                        .append("\"}");
                first = false;
            }
            plantesJson.append("]");

            // Capteur of the parcelle
            String capteurSql = "SELECT id_capteur, type, seuil_min, seuil_max FROM capteurs WHERE id_parcelle = ?";
            PreparedStatement capteurStmt = conn.prepareStatement(capteurSql);
            capteurStmt.setInt(1, parcelleId);
            ResultSet capteurRs = capteurStmt.executeQuery();
            String capteurJson = "null";
            if (capteurRs.next()) {
                capteurJson = "{\"id\":" + capteurRs.getInt("id_capteur")
                        + ",\"type\":\"" + escape(capteurRs.getString("type")) + "\""
                        + ",\"seuil_min\":" + capteurRs.getDouble("seuil_min")
                        + ",\"seuil_max\":" + capteurRs.getDouble("seuil_max") + "}";
            }

            return "{\"nom\":\"" + escape(nom) + "\""
                    + ",\"surface\":" + surface
                    + ",\"type_sol\":\"" + escape(typeSol) + "\""
                    + ",\"adresse\":\"" + escape(adresse) + "\""
                    + ",\"plantes\":" + plantesJson
                    + ",\"capteur\":" + capteurJson + "}";
        } catch (SQLException e) {
            logger.error("Error getting parcelle detail {}", parcelleId, e);
            return null;
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static String insert(String nom, double surface, String typeSol, String adresse, int userId) {
        String sql = "INSERT INTO parcelles (id_user, nom, surface, type_sol, adresse) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, userId);
            stmt.setString(2, nom);
            stmt.setDouble(3, surface);
            stmt.setString(4, typeSol);
            stmt.setString(5, adresse);
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                logger.info("Parcelle created with id {}", id);
                return String.valueOf(id);
            }
            return "ERROR:no generated key";
        } catch (SQLException e) {
            logger.error("Error inserting parcelle", e);
            return "ERROR:" + e.getMessage();
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static int delete(int parcelleId) {
        String sql = "DELETE FROM parcelles WHERE id_parcelle = ?";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, parcelleId);
            int rows = stmt.executeUpdate();
            logger.info("Parcelle {} deleted, {} row(s) affected", parcelleId, rows);
            return rows;
        } catch (SQLException e) {
            logger.error("Error deleting parcelle {}", parcelleId, e);
            return 0;
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static String addPlant(int parcelleId, int planteId) {
        String sql = "INSERT INTO parcelle_plantes (id_parcelle, id_plante) VALUES (?, ?)";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, parcelleId);
            stmt.setInt(2, planteId);
            stmt.executeUpdate();
            logger.info("Plant {} added to parcelle {}", planteId, parcelleId);
            return "OK";
        } catch (SQLException e) {
            logger.error("Error adding plant {} to parcelle {}", planteId, parcelleId, e);
            if (e.getMessage().contains("Duplicate entry")) {
                return "ERROR:Cette plante est déjà dans la parcelle";
            }
            return "ERROR:" + e.getMessage();
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static void removePlant(int parcelleId, int planteId) {
        String sql = "DELETE FROM parcelle_plantes WHERE id_parcelle = ? AND id_plante = ?";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, parcelleId);
            stmt.setInt(2, planteId);
            stmt.executeUpdate();
            logger.info("Plant {} removed from parcelle {}", planteId, parcelleId);
        } catch (SQLException e) {
            logger.error("Error removing plant {} from parcelle {}", planteId, parcelleId, e);
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
