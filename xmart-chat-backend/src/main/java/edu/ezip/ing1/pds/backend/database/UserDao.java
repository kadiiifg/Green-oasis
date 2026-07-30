package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    public static String insert(String prenom, String nom, String email, String password) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement check = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE email = ?");
            check.setString(1, email);
            ResultSet rs = check.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                rs.close(); check.close();
                return "DUPLICATE";
            }
            rs.close(); check.close();

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (prenom, nom, email, password) VALUES (?, ?, ?, ?)"
            );
            ps.setString(1, prenom);
            ps.setString(2, nom);
            ps.setString(3, email);
            ps.setString(4, password);
            ps.executeUpdate();
            ps.close();
            return "OK";
        } catch (Exception e) {
            System.err.println("ERROR INSERT user: " + e.getMessage());
            return "ERROR:" + e.getMessage();
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static String login(String email, String password) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id_user, prenom, nom, email FROM users WHERE email = ? AND password = ?"
            );
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String result = rs.getInt("id_user") + "|" +
                                rs.getString("prenom") + "|" +
                                rs.getString("nom") + "|" +
                                rs.getString("email");
                rs.close(); ps.close();
                return result;
            }
            rs.close(); ps.close();
        } catch (Exception e) {
            System.err.println("ERROR LOGIN: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return null;
    }

    public static List<String> selectAll() {
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id_user, prenom, nom, email FROM users");
            while (rs.next()) {
                result.add(rs.getInt("id_user") + "|" +
                           rs.getString("prenom") + "|" +
                           rs.getString("nom") + "|" +
                           rs.getString("email"));
            }
            rs.close(); stmt.close();
        } catch (Exception e) {
            System.err.println("ERROR SELECT users: " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }
}