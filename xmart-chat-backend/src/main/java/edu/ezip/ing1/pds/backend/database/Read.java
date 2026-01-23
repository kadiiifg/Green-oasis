package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class Read {
    private Read() {
    }

    public static void getAllPlants() {
        String sql = "SELECT * FROM plants";

        try (Connection conn = edu.ezip.ing1.pds.backend.database.Connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getString("species"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Read createRead() {
        return new Read();
    }
}
