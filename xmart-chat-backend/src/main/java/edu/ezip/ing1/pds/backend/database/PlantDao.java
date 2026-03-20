package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlantDao {

    // YAHYA — SELECT
    public static List<String> selectAll() {
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM plants");
            while (rs.next()) {
                result.add("ID: " + rs.getInt("id")
                    + " | Nom: "    + rs.getString("name")
                    + " | Espece: " + rs.getString("species"));
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            System.err.println("Erreur SELECT : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }

    // ILYAS — INSERT
    public static void insert(String nom, String espece) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO plants (name, species) VALUES (?, ?)");
            ps.setString(1, nom);
            ps.setString(2, espece);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("Erreur INSERT : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    // AMINE — DELETE
    public static int delete(int id) {
        int lignes = 0;
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM plants WHERE id = ?");
            ps.setInt(1, id);
            lignes = ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("Erreur DELETE : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return lignes;
    }
}
