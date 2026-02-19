package edu.ezip.ing1.pds.backend.database;

import java.sql.SQLException;

public class DataSource {

    private static final JDBCConnectionPool pool;

    static {
        pool = new JDBCConnectionPool();
    }

    private DataSource() {
    }

    public static java.sql.Connection getConnection() throws SQLException {
        return pool.getConnection();
    }

    public static void releaseConnection(java.sql.Connection conn) {
        pool.returnConnection(conn);
    }

    public static void shutdown() {
        pool.closeAll();
    }

    public static void printPoolStats() {
        pool.printStats();
    }
}
