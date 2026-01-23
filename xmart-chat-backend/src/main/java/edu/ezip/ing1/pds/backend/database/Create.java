
package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Create {

    private Create() {
    }

    public static void insertPlant(String name, String species) {
        String sql = "INSERT INTO plants (name, species) VALUES (?, ?)";

        try (Connection conn = edu.ezip.ing1.pds.backend.database.Connection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, species);

            int rows = ps.executeUpdate();
            System.out.println(rows + " plante insérée.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Create createCreate() {
        return new Create();
    }
}

