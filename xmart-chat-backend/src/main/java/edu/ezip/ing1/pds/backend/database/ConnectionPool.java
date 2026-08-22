package edu.ezip.ing1.pds.backend.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedList;

public class ConnectionPool {

    private final Logger logger = LoggerFactory.getLogger(ConnectionPool.class);

    private final String url;
    private final String user;
    private final String password;
    private final int size;

    private final LinkedList<Connection> available = new LinkedList<>();

    public ConnectionPool(String url, String user, String password, int size) throws SQLException {
        this.url = url;
        this.user = user;
        this.password = password;
        this.size = size;
        for (int i = 0; i < size; i++) {
            available.add(createConnection());
        }
        logger.info("Connection pool initialized with {} connections", size);
    }

    private Connection createConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public synchronized Connection getConnection() throws SQLException {
        if (available.isEmpty()) {
            logger.warn("No available connection, creating a new one");
            return createConnection();
        }
        Connection conn = available.removeFirst();
        if (conn.isClosed()) {
            return createConnection();
        }
        return conn;
    }

    public synchronized void releaseConnection(Connection conn) {
        if (conn == null) {
            return;
        }
        if (available.size() < size) {
            available.addLast(conn);
        } else {
            try {
                conn.close();
            } catch (SQLException e) {
                logger.error("Error while closing connection", e);
            }
        }
    }

    public synchronized void closeAll() {
        for (Connection conn : available) {
            try {
                conn.close();
            } catch (SQLException e) {
                logger.error("Error while closing connection", e);
            }
        }
        available.clear();
        logger.info("Connection pool closed");
    }

    public synchronized int getAvailableCount() {
        return available.size();
    }
}
