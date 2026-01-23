package edu.ezip.ing1.pds.backend.database;

package greenoasis.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CreateSensor {

    // Création d’un capteur (INSERT)
    public void createSensor(String name, double value) {
        String sql = "INSERT INTO sensors (name, value) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setDouble(2, value);

            int rows = ps.executeUpdate();
            System.out.println(rows + " capteur créé.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
