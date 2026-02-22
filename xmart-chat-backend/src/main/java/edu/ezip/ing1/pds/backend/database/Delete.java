package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Delete {

    private Delete() {
    }

    /**
     * Supprime une plante par ID, retourne le nombre de lignes supprimées
     */
    public static int deletePlantById(int id) {
        String sql = "DELETE FROM plants WHERE id = ?";
        Connection conn = null;
        int rows = 0;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rows = ps.executeUpdate();
            System.out.println(rows + " plante(s) supprimée(s).");
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                DataSource.releaseConnection(conn);
            }
        }
        return rows;
    }

    public static Delete createDelete() {
        return new Delete();
    }
}
