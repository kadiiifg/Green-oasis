package edu.ezip.ing1.pds;
import java.sql.*;
public class SensorCreate {
    public static boolean addSensor(String name, String type) {
        String url = "jdbc:mariadb://127.0.0.1:3306/greenoasis_db";
        String user = "appuser";
        String password = "toto";
        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            PreparedStatement pstmt = conn.prepareStatement("INSERT INTO sensors (sensor_name, sensor_type) VALUES (?, ?)");
            pstmt.setString(1, name);
            pstmt.setString(2, type);
            int result = pstmt.executeUpdate();
            conn.close();
            return result > 0;
        } catch (SQLException e) {
            System.out.println("Erreur: " + e.getMessage());
            return false;
        }
    }
    public static void main(String[] args) {
        System.out.println("=== TEST CREATE by ILYAS ===");
        boolean success = addSensor("Pressure Sensor", "pressure");
        System.out.println(success ? "Capteur ajoute !" : "Echec ajout");
    }
}
