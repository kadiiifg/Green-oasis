package edu.ezip.ing1.pds.backend.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class DataSource {

    private static final Logger logger = LoggerFactory.getLogger(DataSource.class);

    private static ConnectionPool pool;

    public static void initialize() throws SQLException {
        DatabaseConfig config = DatabaseConfig.getInstance();
        try {
            Class.forName(config.getDriver());
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC driver not found: " + config.getDriver(), e);
        }
        pool = new ConnectionPool(config.getUrl(), config.getUser(), config.getPassword(), config.getPoolSize());
        logger.info("DataSource initialized");
    }

    public static Connection getConnection() throws SQLException {
        return pool.getConnection();
    }

    public static void releaseConnection(Connection conn) {
        pool.releaseConnection(conn);
    }

    public static void closeAll() {
        if (pool != null) {
            pool.closeAll();
        }
    }

    public static int getAvailableConnections() {
        return pool.getAvailableCount();
    }
}
