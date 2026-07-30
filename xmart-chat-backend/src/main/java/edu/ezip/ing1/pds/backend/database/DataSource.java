package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;

public class DataSource {
    private static ConnectionPool pool;

    public static void initialize() {
        DatabaseConfig config = DatabaseConfig.getInstance();
        pool = new ConnectionPool(
            config.getUrl(),
            config.getUser(),
            config.getPassword(),
            config.getPoolSize()
        );
    }

    public static Connection getConnection() {
        return pool.getConnection();
    }

    public static void releaseConnection(Connection conn) {
        pool.releaseConnection(conn);
    }

    public static void closeAll() {
        if (pool != null) pool.closeAll();
    }

    public static int getAvailableConnections() {
        return pool != null ? pool.getAvailableCount() : 0;
    }
}