package edu.ezip.ing1.pds.backend.database;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedList;

public class JDBCConnectionPool {

    private final LinkedList<java.sql.Connection> availableConnections = new LinkedList<>();
    private final LinkedList<java.sql.Connection> usedConnections = new LinkedList<>();
    private final DatabaseConfig config;
    private final int maxPoolSize;

    public JDBCConnectionPool() {
        this.config = DatabaseConfig.getInstance();
        this.maxPoolSize = config.getMaxPoolSize();
        try {
            Class.forName(config.getDriver());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("JDBC driver not found: " + config.getDriver(), e);
        }
        createInitialConnections(config.getInitialPoolSize());
    }

    private void createInitialConnections(int count) {
        for (int i = 0; i < count; i++) {
            try {
                java.sql.Connection conn = DriverManager.getConnection(
                        config.getUrl(), config.getUser(), config.getPassword());
                availableConnections.add(conn);
            } catch (SQLException e) {
                System.err.println("Warning: could not create initial connection " + (i + 1) + ": " + e.getMessage());
            }
        }
    }

    public synchronized java.sql.Connection getConnection() throws SQLException {
        if (!availableConnections.isEmpty()) {
            java.sql.Connection conn = availableConnections.removeFirst();
            usedConnections.add(conn);
            return conn;
        }
        int totalConnections = availableConnections.size() + usedConnections.size();
        if (totalConnections < maxPoolSize) {
            java.sql.Connection conn = DriverManager.getConnection(
                    config.getUrl(), config.getUser(), config.getPassword());
            usedConnections.add(conn);
            return conn;
        }
        throw new SQLException("Connection pool exhausted: maximum pool size (" + maxPoolSize + ") reached.");
    }

    public synchronized void returnConnection(java.sql.Connection conn) {
        if (conn != null) {
            usedConnections.remove(conn);
            try {
                if (!conn.isClosed() && conn.isValid(2)) {
                    availableConnections.add(conn);
                } else {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public synchronized void closeAll() {
        for (java.sql.Connection conn : availableConnections) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        availableConnections.clear();
        for (java.sql.Connection conn : usedConnections) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        usedConnections.clear();
    }

    public synchronized void printStats() {
        System.out.println("Connection pool stats: available=" + availableConnections.size()
                + ", used=" + usedConnections.size()
                + ", max=" + maxPoolSize);
    }
}
