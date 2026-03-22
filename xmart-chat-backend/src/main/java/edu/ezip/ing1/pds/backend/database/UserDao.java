package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    // ILYAS — LOGIN : retourne "nom|role" si email trouvé, null sinon
    public static String login(String email) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT nom, role FROM users WHERE email = ?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String result = rs.getString("nom") + "|" + rs.getString("role");
                rs.close();
                ps.close();
                return result;
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.err.println("Erreur LOGIN : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return null;
    }

    // ILYAS — SELECT ALL users (admin seulement)
    public static List<String> selectAll() {
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id_user, nom, email, role FROM users");
            while (rs.next()) {
                result.add(rs.getInt("id_user")
                        + "|" + rs.getString("nom")
                        + "|" + rs.getString("email")
                        + "|" + rs.getString("role"));
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            System.err.println("Erreur SELECT users : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }
}