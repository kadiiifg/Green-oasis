package edu.ezip.ing1.pds.backend.server;

import edu.ezip.ing1.pds.backend.database.DataSource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class MainBackend {
    public static void main(String[] args) throws IOException {
        System.out.println("=== Demarrage du backend SIRIUS ===");

        // 1. Lire le port depuis chat-backend-server.properties
        Properties props = new Properties();
        InputStream input = MainBackend.class.getClassLoader()
            .getResourceAsStream("chat-backend-server.properties");
        props.load(input);
        int port = Integer.parseInt(props.getProperty("listeningPort", "45678"));
        System.out.println("Port d'ecoute : " + port);

        // 2. Initialiser le pool de connexions JDBC
        DataSource.initialiser();
        System.out.println("Pool pret. Connexions disponibles : " + DataSource.getNbConnexionsLibres());

        // 3. Fermer proprement avec Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Arret du serveur...");
            DataSource.fermerTout();
        }));

        // 4. Démarrer le serveur — accepte TCP (CLI) et WebSocket (front web)
        new BackendServer(port).demarrer();
    }
}
