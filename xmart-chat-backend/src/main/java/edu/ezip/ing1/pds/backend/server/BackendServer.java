package edu.ezip.ing1.pds.backend.server;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ArrayNode;
import edu.ezip.ing1.pds.backend.database.PlantDao;
import edu.ezip.ing1.pds.backend.request.Request;
import edu.ezip.ing1.pds.backend.request.Response;
import edu.ezip.ing1.pds.business.dto.AskHello;
import edu.ezip.ing1.pds.business.dto.HelloAnswer;
import edu.ezip.ing1.pds.business.dto.Shutdown;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class BackendServer {

    private final int port;
    private final ObjectMapper readerMapper; // UNWRAP_ROOT_VALUE=true  → lit {"request":{...}}
    private final ObjectMapper writerMapper; // WRAP_ROOT_VALUE=true    → écrit {"response":{...}}
    private final ObjectMapper dataMapper;   // neutre                  → données métier

    public BackendServer(int port) {
        this.port = port;
        this.readerMapper = new ObjectMapper();
        this.readerMapper.configure(DeserializationFeature.UNWRAP_ROOT_VALUE, true);
        this.writerMapper = new ObjectMapper();
        this.writerMapper.configure(SerializationFeature.WRAP_ROOT_VALUE, true);
        this.dataMapper = new ObjectMapper();
    }

    public void demarrer() throws IOException {
        System.out.println("=== Serveur backend SIRIUS demarre sur le port " + port + " ===");
        try (ServerSocket serverSocket = new ServerSocket(port)) {

            while (true) {
                System.out.println("En attente d'un client...");
                Socket client = serverSocket.accept();
                System.out.println("Client connecte : " + client.getInetAddress());

                // Lire le premier octet pour detecter TCP classique vs WebSocket (HTTP GET)
                // WebSocket commence par "GET / HTTP" — on regarde le 1er octet : 'G' = 71
                InputStream peek = client.getInputStream();

                final Socket clientFinal = client;
                new Thread(() -> {
                    try {
                        int premierOctet = peek.read();
                        if (premierOctet == 'G') {
                            // Connexion WebSocket : le navigateur envoie "GET / HTTP/1.1 ..."
                            System.out.println("[WS] Connexion WebSocket detectee");
                            new WebRequestHandler(clientFinal, this, premierOctet).handle();
                        } else {
                            // Connexion TCP classique (CLI)
                            System.out.println("[TCP] Connexion TCP classique detectee");
                            traiterClientTCP(clientFinal, premierOctet);
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur detection connexion : " + e.getMessage());
                    }
                }).start();
            }
        }
    }

    private void traiterClientTCP(Socket client, int premierOctet) {
        try (
            DataInputStream  dis = new DataInputStream(client.getInputStream());
            DataOutputStream dos = new DataOutputStream(client.getOutputStream())
        ) {
            // Le premier octet fait partie des 4 octets de la taille
            // On reconstitue l'int : premier octet << 24 | 3 octets suivants
            int b2 = dis.read();
            int b3 = dis.read();
            int b4 = dis.read();
            int taille = (premierOctet << 24) | (b2 << 16) | (b3 << 8) | b4;

            byte[] donnees = new byte[taille];
            dis.readFully(donnees);
            String requeteJson = new String(donnees, "UTF-8");
            System.out.println("Requete TCP recue : " + requeteJson);

            Request requete = readerMapper.readValue(requeteJson, Request.class);
            Response reponse = traiterCommande(requete);

            String reponseJson = writerMapper.writeValueAsString(reponse);
            byte[] reponseBytes = reponseJson.getBytes("UTF-8");
            dos.writeInt(reponseBytes.length);
            dos.write(reponseBytes);
            dos.flush();

        } catch (Exception e) {
            System.err.println("Erreur TCP client : " + e.getMessage());
        } finally {
            try { client.close(); } catch (IOException ignored) {}
        }
    }

    // public pour que WebRequestHandler puisse l'appeler sans dupliquer la logique
    public Response traiterCommande(Request requete) throws Exception {
        String commande = requete.getRequestOrder();
        String corps    = nettoyerCorps(requete.getRequestBody());

        switch (commande) {
            case "CHAT.SELECT_PLANTS": {
                List<String> plantes = PlantDao.selectAll();
                ArrayNode array = dataMapper.createArrayNode();
                for (String p : plantes) array.add(p);
                return new Response(requete.getRequestId(), dataMapper.writeValueAsString(array));
            }
            case "CHAT.INSERT_PLANT": {
                PlantDto dto = dataMapper.readValue(corps, PlantDto.class);
                PlantDao.insert(dto.name, dto.species);
                return new Response(requete.getRequestId(),
                    "{\"message\":\"Plante inseree : " + dto.name + "\"}");
            }
            case "CHAT.DELETE_PLANT": {
                DeleteDto dto = dataMapper.readValue(corps, DeleteDto.class);
                int lignes = PlantDao.delete(dto.id);
                return new Response(requete.getRequestId(),
                    "{\"message\":\"" + lignes + " plante(s) supprimee(s).\"}");
            }
            case "CHAT.HELLO": {
                AskHello hello = dataMapper.readValue(corps, AskHello.class);
                HelloAnswer answer = new HelloAnswer();
                answer.setMessage("Hello " + hello.getName() + " ! Tu as dit : " + hello.getBody());
                return new Response(requete.getRequestId(), dataMapper.writeValueAsString(answer));
            }
            case "CHAT.SHUTDOWN": {
                Shutdown s = dataMapper.readValue(corps, Shutdown.class);
                Shutdown r = new Shutdown();
                r.setReason("SHUTDOWN because of : " + s.getReason());
                return new Response(requete.getRequestId(), dataMapper.writeValueAsString(r));
            }
            default:
                return new Response(requete.getRequestId(),
                    "{\"message\":\"Commande inconnue : " + commande + "\"}");
        }
    }

    private String nettoyerCorps(String corps) {
        if (corps == null) return "{}";
        String c = corps.trim();
        if (c.startsWith("\"") && c.endsWith("\"")) {
            c = c.substring(1, c.length() - 1).replace("\\\"", "\"");
        }
        return c;
    }

    public static class PlantDto  { public String name; public String species; }
    public static class DeleteDto { public int id; }
}
