package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.Collection;

/**
 * Pool de connexions pour gérer les connexions physiques avec la base de données
 * Cette classe gère un ensemble de connexions prêtes à l'emploi
 */
public class JDBCConnectionPool {
    private Collection<Connection> connectionsAvailables;
    private Collection<Connection> connectionsInUse;
    private String url;
    private String user;
    private String password;
    private int poolSize;
    
    /**
     * Constructeur qui initialise le pool avec les paramètres de configuration
     */
    public JDBCConnectionPool(String url, String user, String password, int poolSize) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.poolSize = poolSize;
        this.connectionsAvailables = new LinkedList<>();
        this.connectionsInUse = new LinkedList<>();
        
        // Remplir le pool avec les connexions initiales
        fillPool();
    }
    
    /**
     * Remplit le pool avec le nombre de connexions spécifié
     */
    private synchronized void fillPool() {
        for (int i = 0; i < poolSize; i++) {
            try {
                Connection connection = DriverManager.getConnection(url, user, password);
                connectionsAvailables.add(connection);
            } catch (SQLException e) {
                System.err.println("Erreur lors de la création d'une connexion: " + e.getMessage());
            }
        }
        System.out.println("Pool initialisé avec " + connectionsAvailables.size() + " connexions");
    }
    
    /**
     * Récupère une connexion disponible du pool
     * Si aucune connexion n'est disponible, en crée une nouvelle (jusqu'à la limite)
     */
    public synchronized Connection getConnection() {
        Connection connection = null;
        
        if (connectionsAvailables.size() > 0) {
            // Récupérer une connexion existante
            connection = ((LinkedList<Connection>) connectionsAvailables).removeFirst();
        } else {
            // Créer une nouvelle connexion si le pool n'a pas atteint sa taille max
            try {
                connection = DriverManager.getConnection(url, user, password);
            } catch (SQLException e) {
                System.err.println("Erreur lors de la création d'une connexion: " + e.getMessage());
                return null;
            }
        }
        
        if (connection != null) {
            connectionsInUse.add(connection);
        }
        
        return connection;
    }
    
    /**
     * Remet une connexion dans le pool pour qu'elle soit réutilisée
     */
    public synchronized void releaseConnection(Connection connection) {
        if (connection != null && connectionsInUse.contains(connection)) {
            connectionsInUse.remove(connection);
            connectionsAvailables.add(connection);
        }
    }
    
    /**
     * Ferme toutes les connexions du pool
     */
    public synchronized void closeAllConnections() {
        // Fermer les connexions disponibles
        for (Connection connection : connectionsAvailables) {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Erreur lors de la fermeture d'une connexion: " + e.getMessage());
            }
        }
        connectionsAvailables.clear();
        
        // Fermer les connexions en utilisation
        for (Connection connection : connectionsInUse) {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Erreur lors de la fermeture d'une connexion: " + e.getMessage());
            }
        }
        connectionsInUse.clear();
        
        System.out.println("Toutes les connexions du pool ont été fermées");
    }
    
    /**
     * Retourne le nombre de connexions disponibles
     */
    public synchronized int getAvailableConnectionsCount() {
        return connectionsAvailables.size();
    }
    
    /**
     * Retourne le nombre de connexions en utilisation
     */
    public synchronized int getInUseConnectionsCount() {
        return connectionsInUse.size();
    }
}
