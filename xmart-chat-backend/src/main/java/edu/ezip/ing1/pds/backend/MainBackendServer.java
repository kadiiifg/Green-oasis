package edu.ezip.ing1.pds.backend;

import edu.ezip.ing1.pds.backend.config.ChatServerConfiguration;
import edu.ezip.ing1.pds.backend.database.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Point d'entrée du backend SIRIUS.
 *
 * Ordre de démarrage :
 *   1. Charger la configuration du serveur (port 45678)
 *   2. Initialiser le pool de connexions JDBC (MySQL)
 *   3. Enregistrer un hook d'arrêt propre
 *   4. Démarrer la boucle d'écoute TCP
 */
public class MainBackendServer {

    private static final Logger logger = LoggerFactory.getLogger(MainBackendServer.class);

    public static void main(String[] args) throws IOException {
        logger.info("=== Démarrage du backend SIRIUS ===");

        // 1. Charger la configuration (port d'écoute depuis chat-backend-server.properties)
        ChatServerConfiguration config = ChatServerConfiguration.loadProperties();
        logger.info("Configuration chargée : {}", config);

        // 2. Initialiser le pool de connexions JDBC
        System.out.println("Initialisation du pool de connexions JDBC...");
        DataSource.initialize();
        System.out.println("Pool prêt. Connexions disponibles : " + DataSource.getAvailableConnectionsCount());

        // 3. Hook d'arrêt propre (Ctrl+C ou kill)
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Arrêt du serveur, fermeture du pool...");
            DataSource.shutdown();
            System.out.println("Pool fermé. Au revoir.");
        }));

        // 4. Démarrer le serveur TCP
        ChatBackendServer server = new ChatBackendServer(config.getListeningPort());
        server.start();
    }
}
