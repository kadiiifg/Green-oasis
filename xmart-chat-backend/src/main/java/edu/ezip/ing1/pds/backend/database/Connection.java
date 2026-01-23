package edu.ezip.ing1.pds.backend.database;

import java.sql.DriverManager;
import java.sql.SQLException;

public class Connection {

    private static final String URL = "jdbc:mysql://localhost:3306/GREEN_OASIS";
    private static final String USER = "root";          // à adapter si besoin
    private static final String PASSWORD = "yourpassword"; // mets ton mot de passe MySQL

    public static java.sql.Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
