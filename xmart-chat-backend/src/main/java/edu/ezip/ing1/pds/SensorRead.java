package edu.ezip.ing1.pds;
import java.sql.*;
public class SensorRead {
    public static void listSensors() {
        String url = "jdbc:mariadb://127.0.0.1:3306/greenoasis_db";
        String user = "appuser";
        String password = "toto";
        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM sensors");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("sensor_id") + " | Nom: " + rs.getString("sensor_name") + " | Type: " + rs.getString("sensor_type"));
            }
            conn.close();
        } catch (SQLException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }
    public static void main(String[] args) {
        System.out.println("=== TEST READ by YAHYA ===");
        listSensors();
    }
}
