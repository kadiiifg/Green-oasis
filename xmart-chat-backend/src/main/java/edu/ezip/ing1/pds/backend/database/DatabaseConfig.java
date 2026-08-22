package edu.ezip.ing1.pds.backend.database;

import edu.ezip.ing1.pds.backend.MainBackendServer;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {

    private static DatabaseConfig instance;

    private final String url;                                                                                                                                          
    private final String user;
    private final String password;                                          
    private final String driver;
    private final int poolSize;

    private DatabaseConfig() {
        Properties props = new Properties();
        try (InputStream input = MainBackendServer.class.getClassLoader().getResourceAsStream("database.properties")) {
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Cannot load database.properties", e);
        }
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
        this.driver = props.getProperty("db.driver");
        this.poolSize = Integer.parseInt(props.getProperty("db.pool.size", "10"));
    }

    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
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

    public String getDriver() {
        return driver;
    }

    public int getPoolSize() {
        return poolSize;
    }
}
