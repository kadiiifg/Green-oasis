package edu.ezip.ing1.pds.backend.database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {

    private static DatabaseConfig instance;

    private final String driver;
    private final String url;
    private final String user;
    private final String password;
    private final int initialPoolSize;
    private final int maxPoolSize;

    private DatabaseConfig() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            if (is == null) {
                // fallback: try loading from the project root
                try (InputStream fis = new java.io.FileInputStream("database.properties")) {
                    props.load(fis);
                }
            } else {
                props.load(is);
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot load database.properties", e);
        }
        this.driver = props.getProperty("driver");
        this.url = props.getProperty("url");
        this.user = props.getProperty("user");
        this.password = props.getProperty("password");
        this.initialPoolSize = Integer.parseInt(props.getProperty("pool.initial.size", "5"));
        this.maxPoolSize = Integer.parseInt(props.getProperty("pool.max.size", "10"));
    }

    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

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

    public int getInitialPoolSize() {
        return initialPoolSize;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }
}
