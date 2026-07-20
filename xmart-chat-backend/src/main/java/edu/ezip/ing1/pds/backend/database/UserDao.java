package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    // ILYAS — LOGIN : retourne "prenom|nom|role|email" si email trouvé, null sinon
    public static String login(String email) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT prenom, nom, role, email FROM users WHERE email = ?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String result = rs.getString("prenom") + "|" + rs.getString("nom") + "|" + rs.getString("role") + "|" + rs.getString("email");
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
            ResultSet rs = stmt.executeQuery("SELECT id_user, prenom, nom, email, role FROM users");
            while (rs.next()) {
                result.add(rs.getInt("id_user")
                        + "|" + rs.getString("prenom")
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

    // INSERT — Créer un utilisateur (admin only ou auto-inscription)
    public static String insert(String prenom, String nom, String email, String role) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            // Vérifier si l'email existe déjà
            PreparedStatement check = conn.prepareStatement(
                    "SELECT COUNT(*) FROM users WHERE email = ?");
            check.setString(1, email);
            ResultSet rs = check.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                rs.close();
                check.close();
                return "DUPLICATE";
            }
            rs.close();
            check.close();

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (prenom, nom, email, role) VALUES (?, ?, ?, ?)");
            ps.setString(1, prenom);
            ps.setString(2, nom);
            ps.setString(3, email);
            ps.setString(4, role);
            ps.executeUpdate();
            ps.close();
            return "OK";
        } catch (Exception e) {
            System.err.println("Erreur INSERT user : " + e.getMessage());
            return "ERROR:" + e.getMessage();
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    // UPDATE — Modifier un utilisateur (admin only)
    public static String update(int id, String prenom, String nom, String email, String role) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            // Vérifier si l'email est déjà utilisé par un autre utilisateur
            PreparedStatement check = conn.prepareStatement(
                    "SELECT COUNT(*) FROM users WHERE email = ? AND id_user != ?");
            check.setString(1, email);
            check.setInt(2, id);
            ResultSet rs = check.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                rs.close();
                check.close();
                return "DUPLICATE";
            }
            rs.close();
            check.close();

            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users SET prenom = ?, nom = ?, email = ?, role = ? WHERE id_user = ?");
            ps.setString(1, prenom);
            ps.setString(2, nom);
            ps.setString(3, email);
            ps.setString(4, role);
            ps.setInt(5, id);
            int lignes = ps.executeUpdate();
            ps.close();
            return lignes > 0 ? "OK" : "NOT_FOUND";
        } catch (Exception e) {
            System.err.println("Erreur UPDATE user : " + e.getMessage());
            return "ERROR:" + e.getMessage();
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    // DELETE — Supprimer un utilisateur (admin only)
    public static String delete(int id) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM users WHERE id_user = ?");
            ps.setInt(1, id);
            int lignes = ps.executeUpdate();
            ps.close();
            return lignes > 0 ? "OK" : "NOT_FOUND";
        } catch (Exception e) {
            System.err.println("Erreur DELETE user : " + e.getMessage());
            return "ERROR:" + e.getMessage();
        } finally {
            DataSource.releaseConnection(conn);
        }
    }
}