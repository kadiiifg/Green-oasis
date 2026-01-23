package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Delete {

    private Delete() {
    }

    public static void deletePlantById(int id) {
        String sql = "DELETE FROM plants WHERE id = ?";

        try (Connection conn = edu.ezip.ing1.pds.backend.database.Connection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();
            System.out.println(rows + " plante supprimée.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Delete createDelete() {
        return new Delete();
    }
}
