package edu.ezip.ing1.pds.backend.database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Classe Singleton pour lire la configuration de la base de données 
 * depuis le fichier database.properties
 */
public class DatabaseConfiguration {
    private static DatabaseConfiguration instance;
    
    private String driver;
    private String url;
    private String user;
    private String password;
    private int poolSize;
    
    private DatabaseConfiguration() {
        loadConfiguration();
    }
    
    /**
     * Obtient l'instance singleton de DatabaseConfiguration
     */
    public static synchronized DatabaseConfiguration getInstance() {
        if (instance == null) {
            instance = new DatabaseConfiguration();
        }
        return instance;
    }
    
    /**
     * Charge la configuration depuis le fichier database.properties
     */
    private void loadConfiguration() {
        Properties props = new Properties();
        try (InputStream input = DatabaseConfiguration.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (input == null) {
                throw new RuntimeException("Fichier database.properties non trouvé!");
            }
            props.load(input);
            
            this.driver = props.getProperty("db.driver");
            this.url = props.getProperty("db.url");
            this.user = props.getProperty("db.user");
            this.password = props.getProperty("db.password");
            this.poolSize = Integer.parseInt(props.getProperty("db.pool.size", "10"));
            
            // Charger le driver
            try {
                Class.forName(driver);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException("Driver JDBC non trouvé: " + driver, e);
            }
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture de database.properties", e);
        }
    }
    
    // Getters
    public String getDriver() {
        return driver;
    }
    
    public String getUrl() {
        return url;
    }
    
    public String getUser() {
        return user;
    }
    
    public String getPassword() {
        return password;
    }
    
    public int getPoolSize() {
        return poolSize;
    }
}
