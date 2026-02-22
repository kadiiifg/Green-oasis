package edu.ezip.ing1.pds.backend.database;

// ...existing code...

/**
 * Classe Connection - Interface simplifiée pour obtenir des connexions du pool
 * Cette classe utilise le DataSource pour récupérer les connexions
 */
public class Connection {

    /**
     * Obtient une connexion logique depuis le pool de connexions
     * @return une connexion disponible du pool
     */
    public static java.sql.Connection getConnection() {
        try {
            return DataSource.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Remet une connexion dans le pool pour réutilisation
     * IMPORTANT: Appelez cette méthode quand vous avez fini d'utiliser la connexion
     * @param connection la connexion à rendre
     */
    public static void releaseConnection(java.sql.Connection connection) {
        if (connection != null) {
            DataSource.releaseConnection(connection);
        }
    }
}
