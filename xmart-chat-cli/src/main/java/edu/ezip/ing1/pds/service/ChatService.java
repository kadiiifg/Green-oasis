package edu.ezip.ing1.pds.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import edu.ezip.ing1.pds.config.ChatCliConfig;
import edu.ezip.ing1.pds.request.Request;
import edu.ezip.ing1.pds.request.Response;

import java.io.*;
import java.net.Socket;
import java.util.UUID;

/**
 * Service CLI : envoie des requêtes JSON au backend via socket TCP.
 *
 * Protocole :
 *   Envoi   : [4 octets taille] [JSON bytes]
 *   Réponse : [4 octets taille] [JSON bytes]
 *
 * Commandes disponibles :
 *   - sendHello(name, message)    → CHAT.HELLO
 *   - sendShutdown(reason)        → CHAT.SHUTDOWN
 *   - selectPlants()              → CHAT.SELECT_PLANTS
 *   - insertPlant(name, species)  → CHAT.INSERT_PLANT
 *   - deletePlant(id)             → CHAT.DELETE_PLANT
 */
public class ChatService {

    private final ChatCliConfig config;
    private final ObjectMapper writerMapper;
    private final ObjectMapper readerMapper;

    public ChatService(ChatCliConfig config) {
        this.config = config;

        // Mapper pour sérialiser les requêtes (avec wrapping root)
        this.writerMapper = new ObjectMapper();
        this.writerMapper.configure(SerializationFeature.WRAP_ROOT_VALUE, true);

        // Mapper pour désérialiser les réponses (avec unwrapping root)
        this.readerMapper = new ObjectMapper();
        this.readerMapper.configure(DeserializationFeature.UNWRAP_ROOT_VALUE, true);
        this.readerMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * Méthode centrale : construit et envoie une requête, retourne le corps de la réponse.
     */
    private String sendRequest(String requestOrder, String bodyJson) throws IOException {
        Request request = new Request();
        request.requestId = UUID.randomUUID().toString();
        request.requestOrder = requestOrder;
        request.requestBody = bodyJson;

        String requestJson = writerMapper.writeValueAsString(request);
        byte[] requestBytes = requestJson.getBytes("UTF-8");

        try (
            Socket socket = new Socket(config.getChatServerHost(), config.getChatServerPort());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream())
        ) {
            // Envoi : taille puis JSON
            dos.writeInt(requestBytes.length);
            dos.write(requestBytes);
            dos.flush();

            // Réception : taille puis JSON
            int responseLength = dis.readInt();
            byte[] responseBytes = new byte[responseLength];
            dis.readFully(responseBytes);
            String responseJson = new String(responseBytes, "UTF-8");

            // Désérialiser la réponse
            Response response = readerMapper.readValue(responseJson, Response.class);
            return response.responseBody != null ? response.responseBody : "";
        }
    }

    // ---- HELLO ----
    public void sendHello(String name, String message) throws IOException {
        // Échapper les guillemets dans les chaînes
        String body = String.format("{\"name\":\"%s\",\"body\":\"%s\"}",
                name.replace("\"", "\\\""), message.replace("\"", "\\\""));
        String result = sendRequest("CHAT.HELLO", body);
        System.out.println("Réponse : " + result);
    }

    // ---- SHUTDOWN ----
    public void sendShutdown(String reason) throws IOException {
        String body = String.format("{\"reason\":\"%s\"}", reason.replace("\"", "\\\""));
        String result = sendRequest("CHAT.SHUTDOWN", body);
        System.out.println("Réponse : " + result);
    }

    // ---- SELECT (liste toutes les plantes) ----
    public void selectPlants() throws IOException {
        String result = sendRequest("CHAT.SELECT_PLANTS", "{}");
        System.out.println("=== Plantes dans la base ===");
        System.out.println(result);
    }

    // ---- INSERT ----
    public void insertPlant(String name, String species) throws IOException {
        String body = String.format("{\"name\":\"%s\",\"species\":\"%s\"}",
                name.replace("\"", "\\\""), species.replace("\"", "\\\""));
        String result = sendRequest("CHAT.INSERT_PLANT", body);
        System.out.println("Réponse : " + result);
    }

    // ---- DELETE ----
    public void deletePlant(int id) throws IOException {
        String body = String.format("{\"id\":%d}", id);
        String result = sendRequest("CHAT.DELETE_PLANT", body);
        System.out.println("Réponse : " + result);
    }
}
