package edu.ezip.ing1.pds;
import java.sql.*;
public class SensorDelete {
    public static boolean removeSensor(int sensorId) {
        String url = "jdbc:mariadb://127.0.0.1:3306/greenoasis_db";
        String user = "appuser";
        String password = "toto";
        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            PreparedStatement pstmt = conn.prepareStatement("DELETE FROM sensors WHERE sensor_id = ?");
            pstmt.setInt(1, sensorId);
            int result = pstmt.executeUpdate();
            conn.close();
            return result > 0;
        } catch (SQLException e) {
            System.out.println("Erreur: " + e.getMessage());
            return false;
        }
    }
    public static void main(String[] args) {
        System.out.println("=== TEST DELETE by AMINE ===");
        boolean success = removeSensor(5);
        System.out.println(success ? "Capteur supprime !" : "Capteur introuvable");
    }
}
