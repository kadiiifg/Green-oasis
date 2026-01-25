package edu.ezip.ing1.pds;

import java.sql.*;

public class TestDatabase {
    
    public static void main(String[] args) {
        String url = "jdbc:mariadb://127.0.0.1:3306/greenoasis_db";
        String user = "appuser";
        String password = "toto";
        
        System.out.println("=== TEST CONNEXION DATABASE ===");
        
        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connexion OK !");
            
            System.out.println("\n=== LISTE DES CAPTEURS ===");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM sensors");
            
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("sensor_id") + " | Nom: " + rs.getString("sensor_name") + " | Type: " + rs.getString("sensor_type"));
            }
            
            System.out.println("\n=== AJOUT D'UN CAPTEUR ===");
            PreparedStatement pstmt = conn.prepareStatement("INSERT INTO sensors (sensor_name, sensor_type) VALUES (?, ?)");
            pstmt.setString(1, "Light Sensor");
            pstmt.setString(2, "Light");
            pstmt.executeUpdate();
            System.out.println("Capteur ajoute !");
            
            System.out.println("\n=== SUPPRESSION DU CAPTEUR ===");
            PreparedStatement pstmt2 = conn.prepareStatement("DELETE FROM sensors WHERE sensor_id = ?");
            pstmt2.setInt(1, 4);
            int deleted = pstmt2.executeUpdate();
            System.out.println(deleted + " capteur supprime !");
            
            conn.close();
            System.out.println("\nTEST TERMINE !");
            
        } catch (SQLException e) {
            System.out.println("ERREUR: " + e.getMessage());
        }
    }
}
