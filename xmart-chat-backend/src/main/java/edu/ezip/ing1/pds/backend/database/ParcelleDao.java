package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParcelleDao {

    // AMINE — SELECT toutes les parcelles
    public static List<String> selectAll() {
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT p.id_parcelle, p.nom, p.surface, p.type_sol, " +
                            "       (SELECT COUNT(*) FROM alertes a WHERE a.id_parcelle = p.id_parcelle) AS nb_alertes " +
                            "FROM PARCELLE p");
            while (rs.next()) {
                result.add(rs.getInt("id_parcelle")
                        + "|" + rs.getString("nom")
                        + "|" + rs.getDouble("surface")
                        + "|" + rs.getString("type_sol")
                        + "|" + rs.getInt("nb_alertes"));
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            System.err.println("Erreur SELECT parcelles : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }

    // AMINE — DETAIL d'une parcelle : infos + plantes cultivées
    public static String detail(int id) {
        Connection conn = null;
        StringBuilder sb = new StringBuilder();
        try {
            conn = DataSource.getConnection();

            // Infos parcelle
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM PARCELLE WHERE id_parcelle = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                sb.append(rs.getInt("id_parcelle"))
                        .append("|").append(rs.getString("nom"))
                        .append("|").append(rs.getDouble("surface"))
                        .append("|").append(rs.getString("type_sol"))
                        .append("|").append(rs.getDate("date_plantation"));
            }
            rs.close();
            ps.close();

            // Plantes cultivées sur cette parcelle
            PreparedStatement ps2 = conn.prepareStatement(
                    "SELECT pl.nom FROM plantes pl " +
                            "JOIN cultiver c ON c.id_plantes = pl.id_plantes " +
                            "WHERE c.id_parcelle = ?");
            ps2.setInt(1, id);
            ResultSet rs2 = ps2.executeQuery();
            sb.append("|plantes:");
            while (rs2.next()) {
                sb.append(rs2.getString("nom")).append(",");
            }
            rs2.close();
            ps2.close();

        } catch (Exception e) {
            System.err.println("Erreur DETAIL parcelle : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return sb.toString();
    }

    // ILYAS — DELETE parcelle (admin)
    public static int delete(int id) {
        int lignes = 0;
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM PARCELLE WHERE id_parcelle = ?");
            ps.setInt(1, id);
            lignes = ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("Erreur DELETE parcelle : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return lignes;
    }
}