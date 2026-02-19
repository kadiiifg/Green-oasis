package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Update {

    private Update() {
    }

    public static void updatePlant(int id, String name, String species) {
        String sql = "UPDATE plants SET name = ?, species = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, species);
            ps.setInt(3, id);
            int rows = ps.executeUpdate();
            System.out.println(rows + " plante mise à jour.");
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                DataSource.releaseConnection(conn);
            }
        }
    }

    public static Update createUpdate() {
        return new Update();
    }
}
