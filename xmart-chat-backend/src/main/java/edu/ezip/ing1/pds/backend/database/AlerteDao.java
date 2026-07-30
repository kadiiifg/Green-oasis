package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlerteDao {

    public static void insert(int capteurId, int parcelleId, String message) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO alertes (id_capteur, id_parcelle, message) VALUES (?, ?, ?)"
            );
            ps.setInt(1, capteurId);
            ps.setInt(2, parcelleId);
            ps.setString(3, message);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("ERROR INSERT alerte: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static List<String> selectByParcelle(int parcelleId) {
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id_alerte, message, date_alerte FROM alertes WHERE id_parcelle = ? ORDER BY date_alerte DESC"
            );
            ps.setInt(1, parcelleId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.add(rs.getInt("id_alerte") + "|" +
                           rs.getString("message") + "|" +
                           rs.getString("date_alerte"));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.err.println("ERROR SELECT alertes: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }
}