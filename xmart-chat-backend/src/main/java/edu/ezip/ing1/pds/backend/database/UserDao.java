package edu.ezip.ing1.pds.backend.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    private static final Logger logger = LoggerFactory.getLogger(UserDao.class);

    public static String insert(String prenom, String nom, String email, String password) {
        String sql = "INSERT INTO users (prenom, nom, email, password) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, prenom);
            stmt.setString(2, nom);
            stmt.setString(3, email);
            stmt.setString(4, password);
            stmt.executeUpdate();
            logger.info("User created: {}", email);
            return "OK";
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
                logger.warn("Duplicate email: {}", email);
                return "DUPLICATE";
            }
            logger.error("Error inserting user", e);
            return "ERROR:" + e.getMessage();
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static String login(String email, String password) {
        String sql = "SELECT id_user, prenom, nom, email FROM users WHERE email = ? AND password = ?";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_user") + "|" + rs.getString("prenom") + "|"
                        + rs.getString("nom") + "|" + rs.getString("email");
            }
            return null;
        } catch (SQLException e) {
            logger.error("Error during login", e);
            return null;
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static List<String> selectAll() {
        List<String> users = new ArrayList<>();
        String sql = "SELECT id_user, prenom, nom, email FROM users";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                users.add(rs.getInt("id_user") + "|" + rs.getString("prenom") + "|"
                        + rs.getString("nom") + "|" + rs.getString("email"));
            }
        } catch (SQLException e) {
            logger.error("Error selecting users", e);
        } finally {
            DataSource.releaseConnection(conn);
        }
        return users;
    }
}
