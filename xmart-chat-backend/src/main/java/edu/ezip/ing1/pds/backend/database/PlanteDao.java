package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlanteDao {

    public static List<String> selectAll() {
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id_plante, nom, espece FROM plantes");
            while (rs.next()) {
                result.add(rs.getInt("id_plante") + "|" +
                           rs.getString("nom") + "|" +
                           rs.getString("espece"));
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            System.err.println("ERROR SELECT plantes: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }

    public static void insert(String nom, String espece) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO plantes (nom, espece) VALUES (?, ?)"
            );
            ps.setString(1, nom);
            ps.setString(2, espece);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("ERROR INSERT plante: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
    }
}