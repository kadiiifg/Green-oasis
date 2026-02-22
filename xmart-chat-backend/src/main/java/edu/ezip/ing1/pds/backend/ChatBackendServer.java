package edu.ezip.ing1.pds.backend;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import edu.ezip.ing1.pds.backend.request.Request;
import edu.ezip.ing1.pds.backend.request.Response;
import edu.ezip.ing1.pds.business.server.RequestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Serveur TCP du backend SIRIUS.
 *
 * Protocole réseau :
 *   Envoi   : [4 octets = taille du JSON] [bytes du JSON]
 *   Réception : idem
 *
 * Le serveur tourne en boucle et traite les clients un par un.
 */
public class ChatBackendServer {

    private final Logger logger = LoggerFactory.getLogger(ChatBackendServer.class);

    private final int listeningPort;
    private boolean running = true;

    public ChatBackendServer(int listeningPort) {
        this.listeningPort = listeningPort;
    }

    /**
     * Démarre le serveur. Boucle infinie d'acceptation de clients.
     */
    public void start() throws IOException {
        logger.info("Démarrage du serveur sur le port {}", listeningPort);
        System.out.println("=== Serveur backend SIRIUS démarré sur le port " + listeningPort + " ===");

        try (ServerSocket serverSocket = new ServerSocket(listeningPort)) {
            while (running) {
                System.out.println("En attente d'un client...");
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connecté : " + clientSocket.getInetAddress());
                handleClient(clientSocket);
            }
        }
    }

    /**
     * Traite un client connecté :
     * 1. Lit la requête JSON
     * 2. La désérialise en objet Request
     * 3. La dispatche vers RequestService
     * 4. Renvoie la réponse JSON
     */
    private void handleClient(Socket clientSocket) {
        // Pour la lecture : on désactive WRAP_ROOT_VALUE
        final ObjectMapper readerMapper = new ObjectMapper();
        readerMapper.configure(DeserializationFeature.UNWRAP_ROOT_VALUE, true);

        // Pour l'écriture : on active WRAP_ROOT_VALUE
        final ObjectMapper writerMapper = new ObjectMapper();
        writerMapper.configure(SerializationFeature.WRAP_ROOT_VALUE, true);

        try (
            DataInputStream dis = new DataInputStream(clientSocket.getInputStream());
            DataOutputStream dos = new DataOutputStream(clientSocket.getOutputStream())
        ) {
            // 1. Lire la taille puis le JSON de la requête
            int length = dis.readInt();
            byte[] data = new byte[length];
            dis.readFully(data);
            String requestJson = new String(data, "UTF-8");
            logger.debug("Requête reçue : {}", requestJson);
            System.out.println("Requête JSON reçue : " + requestJson);

            // 2. Désérialiser
            Request request = readerMapper.readValue(requestJson, Request.class);

            // 3. Traiter via RequestService
            Response response = RequestService.getInstance().handleRequest(request);

            // 4. Sérialiser et envoyer la réponse
            String responseJson = writerMapper.writeValueAsString(response);
            byte[] responseBytes = responseJson.getBytes("UTF-8");
            dos.writeInt(responseBytes.length);
            dos.write(responseBytes);
            dos.flush();

            System.out.println("Réponse envoyée : " + responseJson);

        } catch (Exception e) {
            logger.error("Erreur lors du traitement du client", e);
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException ignored) {
            }
        }
    }

    public void stop() {
        this.running = false;
    }
}
