package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;

/**
 * Classe DataSource - Fournisseur de connexions logiques aux clients
 * Cette classe fournit une interface statique pour accéder aux connexions du pool
 */
public class DataSource {
    private static JDBCConnectionPool pool;
    
    /**
     * Initialise le DataSource avec la configuration de la base de données
     * Doit être appelée une seule fois au démarrage de l'application
     */
    public static synchronized void initialize() {
        if (pool == null) {
            DatabaseConfiguration config = DatabaseConfiguration.getInstance();
            pool = new JDBCConnectionPool(
                    config.getUrl(),
                    config.getUser(),
                    config.getPassword(),
                    config.getPoolSize()
            );
        }
    }
    
    /**
     * Obtient une connexion du pool
     * Représente une connexion logique au client
     */
    public static Connection getConnection() {
        if (pool == null) {
            initialize();
        }
        return pool.getConnection();
    }
    
    /**
     * Remet une connexion dans le pool pour réutilisation
     */
    public static void releaseConnection(Connection connection) {
        if (pool != null) {
            pool.releaseConnection(connection);
        }
    }
    
    /**
     * Ferme tous les pools et toutes les connexions
     * Doit être appelée lors de l'arrêt de l'application
     */
    public static void shutdown() {
        if (pool != null) {
            pool.closeAllConnections();
            pool = null;
        }
    }
    
    /**
     * Obtient le nombre de connexions disponibles (pour monitoring)
     */
    public static int getAvailableConnectionsCount() {
        return pool != null ? pool.getAvailableConnectionsCount() : 0;
    }
    
    /**
     * Obtient le nombre de connexions en utilisation (pour monitoring)
     */
    public static int getInUseConnectionsCount() {
        return pool != null ? pool.getInUseConnectionsCount() : 0;
    }
}
