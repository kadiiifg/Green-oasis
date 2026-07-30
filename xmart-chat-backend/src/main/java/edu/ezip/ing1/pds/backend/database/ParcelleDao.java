package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParcelleDao {

    public static List<String> selectByUser(int userId) {
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id_parcelle, nom, surface, type_sol, adresse FROM parcelles WHERE id_user = ?"
            );
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.add(rs.getInt("id_parcelle") + "|" +
                           rs.getString("nom") + "|" +
                           rs.getDouble("surface") + "|" +
                           rs.getString("type_sol") + "|" +
                           rs.getString("adresse"));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.err.println("ERROR SELECT parcelles by user: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }

    public static String detail(int parcelleId) {
        Connection conn = null;
        StringBuilder sb = new StringBuilder();
        try {
            conn = DataSource.getConnection();

            // Infos parcelle
            PreparedStatement ps = conn.prepareStatement(
                "SELECT nom, surface, type_sol, adresse FROM parcelles WHERE id_parcelle = ?"
            );
            ps.setInt(1, parcelleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                sb.append("{\"nom\":\"").append(rs.getString("nom")).append("\",");
                sb.append("\"surface\":").append(rs.getDouble("surface")).append(",");
                sb.append("\"type_sol\":\"").append(rs.getString("type_sol")).append("\",");
                sb.append("\"adresse\":\"").append(rs.getString("adresse")).append("\",");
            } else {
                return null;
            }
            rs.close();
            ps.close();

            // Plantes
            sb.append("\"plantes\":[");
            ps = conn.prepareStatement(
                "SELECT p.id_plante, p.nom, p.espece FROM plantes p " +
                "JOIN parcelle_plantes pp ON pp.id_plante = p.id_plante " +
                "WHERE pp.id_parcelle = ?"
            );
            ps.setInt(1, parcelleId);
            rs = ps.executeQuery();
            boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(",");
                sb.append("{\"id\":").append(rs.getInt("id_plante"))
                  .append(",\"nom\":\"").append(rs.getString("nom")).append("\"")
                  .append(",\"espece\":\"").append(rs.getString("espece")).append("\"}");
                first = false;
            }
            sb.append("],");
            rs.close();
            ps.close();

            // Capteur (avec gestion d'erreur si la méthode n'existe pas)
            sb.append("\"capteur\":");
            try {
                CapteurDao.Capteur capteur = CapteurDao.selectByParcelle(parcelleId);
                if (capteur != null) {
                    sb.append("{\"id\":").append(capteur.id)
                      .append(",\"type\":\"").append(capteur.type).append("\"")
                      .append(",\"seuil_min\":").append(capteur.seuilMin)
                      .append(",\"seuil_max\":").append(capteur.seuilMax).append("}");
                } else {
                    sb.append("null");
                }
            } catch (Exception e) {
                sb.append("null");
            }

            sb.append("}");

        } catch (Exception e) {
            System.err.println("ERROR DETAIL parcelle: " + e.getMessage());
            return null;
        } finally {
            DataSource.releaseConnection(conn);
        }
        return sb.toString();
    }

    public static String insert(String nom, double surface, String typeSol, String adresse, int userId) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO parcelles (nom, surface, type_sol, adresse, id_user) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, nom);
            ps.setDouble(2, surface);
            ps.setString(3, typeSol);
            ps.setString(4, adresse);
            ps.setInt(5, userId);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                keys.close();
                ps.close();
                return String.valueOf(id);
            }
            keys.close();
            ps.close();
            return "ERROR: No ID generated";
        } catch (Exception e) {
            System.err.println("ERROR INSERT parcelle: " + e.getMessage());
            return "ERROR:" + e.getMessage();
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static int delete(int parcelleId) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM parcelles WHERE id_parcelle = ?");
            ps.setInt(1, parcelleId);
            int rows = ps.executeUpdate();
            ps.close();
            return rows;
        } catch (Exception e) {
            System.err.println("ERROR DELETE parcelle: " + e.getMessage());
            return 0;
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static void addPlant(int parcelleId, int planteId) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO parcelle_plantes (id_parcelle, id_plante) VALUES (?, ?)"
            );
            ps.setInt(1, parcelleId);
            ps.setInt(2, planteId);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("ERROR ADD plant: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static void removePlant(int parcelleId, int planteId) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM parcelle_plantes WHERE id_parcelle = ? AND id_plante = ?"
            );
            ps.setInt(1, parcelleId);
            ps.setInt(2, planteId);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("ERROR REMOVE plant: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
    }
}