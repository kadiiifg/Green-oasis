package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;

public class DataSource {
    private static ConnectionPool pool;

    public static void initialiser() {
        DatabaseConfig config = DatabaseConfig.getInstance();
        pool = new ConnectionPool(
            config.getUrl(),
            config.getUser(),
            config.getPassword(),
            config.getPoolSize()
        );
    }

    public static Connection getConnection()              { return pool.getConnection(); }
    public static void releaseConnection(Connection conn) { pool.releaseConnection(conn); }
    public static void fermerTout()                       { if (pool != null) pool.fermerTout(); }
    public static int  getNbConnexionsLibres()            { return pool != null ? pool.getNbLibres() : 0; }
}
