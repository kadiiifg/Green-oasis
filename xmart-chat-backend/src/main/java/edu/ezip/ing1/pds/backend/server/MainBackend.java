package edu.ezip.ing1.pds.backend.server;

import edu.ezip.ing1.pds.backend.database.DataSource;

import java.io.InputStream;
import java.util.Properties;

public class MainBackend {
    public static void main(String[] args) throws Exception {
        System.out.println("=== Starting Green Oasis Backend ===");

        // Load port
        Properties props = new Properties();
        InputStream input = MainBackend.class.getClassLoader()
            .getResourceAsStream("chat-backend-server.properties");
        props.load(input);
        int port = Integer.parseInt(props.getProperty("listeningPort", "45678"));
        System.out.println("Listening on port: " + port);

        // Initialize connection pool
        DataSource.initialize();
        System.out.println("Connection pool ready. Available connections: " + DataSource.getAvailableConnections());

        // Shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down server...");
            DataSource.closeAll();
        }));

        // Start server
        new BackendServer(port).start();
    }
}