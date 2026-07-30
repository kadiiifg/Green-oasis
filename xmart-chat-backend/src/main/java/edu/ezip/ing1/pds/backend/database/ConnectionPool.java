package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedList;

public class ConnectionPool {
    private LinkedList<Connection> free = new LinkedList<>();
    private LinkedList<Connection> used = new LinkedList<>();

    public ConnectionPool(String url, String user, String password, int size) {
        System.out.println("Initializing connection pool...");
        for (int i = 0; i < size; i++) {
            try {
                Connection conn = DriverManager.getConnection(url, user, password);
                free.add(conn);
            } catch (SQLException e) {
                System.err.println("Error creating connection: " + e.getMessage());
            }
        }
        System.out.println("Pool initialized with " + free.size() + " connections");
    }

    public synchronized Connection getConnection() {
        if (free.isEmpty()) {
            System.err.println("No free connection available!");
            return null;
        }
        Connection conn = free.removeFirst();
        used.add(conn);
        return conn;
    }

    public synchronized void releaseConnection(Connection conn) {
        if (conn != null) {
            used.remove(conn);
            free.add(conn);
        }
    }

    public synchronized void closeAll() {
        for (Connection conn : free) try { conn.close(); } catch (SQLException ignored) {}
        for (Connection conn : used) try { conn.close(); } catch (SQLException ignored) {}
        System.out.println("All connections closed.");
    }

    public synchronized int getAvailableCount() { return free.size(); }
}