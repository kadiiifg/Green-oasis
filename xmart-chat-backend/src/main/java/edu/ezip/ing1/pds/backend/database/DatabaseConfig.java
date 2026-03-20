package edu.ezip.ing1.pds.backend.database;

import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private static DatabaseConfig instance;
    private String url;
    private String user;
    private String password;
    private int poolSize;

    private DatabaseConfig() {
        try {
            Properties props = new Properties();
            InputStream input = getClass().getClassLoader()
                .getResourceAsStream("database.properties");
            props.load(input);
            this.url      = props.getProperty("db.url");
            this.user     = props.getProperty("db.user");
            this.password = props.getProperty("db.password");
            this.poolSize = Integer.parseInt(props.getProperty("db.pool.size", "5"));
            Class.forName(props.getProperty("db.driver"));
        } catch (Exception e) {
            throw new RuntimeException("Erreur chargement database.properties : " + e.getMessage());
        }
    }

    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public String getUrl()      { return url; }
    public String getUser()     { return user; }
    public String getPassword() { return password; }
    public int    getPoolSize() { return poolSize; }
}
