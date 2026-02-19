package edu.ezip.ing1.pds.backend.database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Delete {

    private Delete() {
    }

    public static void deletePlantById(int id) {
        String sql = "DELETE FROM plants WHERE id = ?";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows + " plante supprimée.");
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                DataSource.releaseConnection(conn);
            }
        }
    }

    public static Delete createDelete() {
        return new Delete();
    }
}