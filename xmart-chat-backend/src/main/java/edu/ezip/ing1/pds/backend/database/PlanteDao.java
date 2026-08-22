package edu.ezip.ing1.pds.backend.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlanteDao {

    private static final Logger logger = LoggerFactory.getLogger(PlanteDao.class);

    public static List<String> selectAll() {
        List<String> plantes = new ArrayList<>();
        String sql = "SELECT id_plante, nom, espece FROM plantes ORDER BY nom";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                plantes.add(rs.getInt("id_plante") + "|" + rs.getString("nom") + "|" + rs.getString("espece"));
            }
        } catch (SQLException e) {
            logger.error("Error selecting plantes", e);
        } finally {
            DataSource.releaseConnection(conn);
        }
        return plantes;
    }

    public static void insert(String nom, String espece) {
        String sql = "INSERT INTO plantes (nom, espece) VALUES (?, ?)";
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, nom);
            stmt.setString(2, espece);
            stmt.executeUpdate();
            logger.info("Plante created: {}", nom);
        } catch (SQLException e) {
            logger.error("Error inserting plante", e);
        } finally {
            DataSource.releaseConnection(conn);
        }
    }
}
