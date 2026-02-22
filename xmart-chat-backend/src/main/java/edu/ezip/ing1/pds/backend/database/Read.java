package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Read {

    private Read() {
    }

    /**
     * Retourne toutes les plantes sous forme de List<String>
     * (sérialisable en JSON pour la réponse au CLI)
     */
    public static List<String> getAllPlants() {
        String sql = "SELECT * FROM plants";
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String line = "ID: " + rs.getInt("id")
                        + " | Name: " + rs.getString("name")
                        + " | Species: " + rs.getString("species");
                result.add(line);
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                DataSource.releaseConnection(conn);
            }
        }
        return result;
    }

    /**
     * Retourne une plante par ID (utilise PreparedStatement)
     */
    public static String getPlantById(int id) {
        String sql = "SELECT * FROM plants WHERE id = ?";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String line = "ID: " + rs.getInt("id")
                        + " | Name: " + rs.getString("name")
                        + " | Species: " + rs.getString("species");
                rs.close();
                ps.close();
                return line;
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                DataSource.releaseConnection(conn);
            }
        }
        return "Aucune plante trouvée avec l'ID: " + id;
    }

    public static Read createRead() {
        return new Read();
    }
}
