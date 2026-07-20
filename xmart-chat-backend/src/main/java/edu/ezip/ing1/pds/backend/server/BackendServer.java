package edu.ezip.ing1.pds.backend.server;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ArrayNode;
import edu.ezip.ing1.pds.backend.database.AbonneDao;
import edu.ezip.ing1.pds.backend.database.CapteurDao;
import edu.ezip.ing1.pds.backend.database.ParcelleDao;
import edu.ezip.ing1.pds.backend.database.PlantDao;
import edu.ezip.ing1.pds.backend.database.UserDao;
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
        
        // Démarrer la surveillance des seuils et alertes
        //NotificationService.surveillerSeuils();

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            while (true) {
                System.out.println("En attente d'un client...");
                Socket client = serverSocket.accept();
                System.out.println("Client connecte : " + client.getInetAddress());

                InputStream peek = client.getInputStream();
                final Socket clientFinal = client;
                new Thread(() -> {
                    try {
                        int premierOctet = peek.read();
                        if (premierOctet == 'G') {
                            System.out.println("[WS] Connexion WebSocket detectee");
                            new WebRequestHandler(clientFinal, this, premierOctet).handle();
                        } else {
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

            // ── PLANTS (existant) ──────────────────────────────────────────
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

            // ── LOGIN ──────────────────────────────────────────────────────
            case "CHAT.LOGIN": {
                LoginDto dto = dataMapper.readValue(corps, LoginDto.class);
                String result = UserDao.login(dto.email);
                if (result == null) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"Email non trouve\"}");
                }
                String[] parts = result.split("\\|");
                return new Response(requete.getRequestId(),
                        "{\"prenom\":\"" + parts[0] + "\",\"nom\":\"" + parts[1] + "\",\"role\":\"" + parts[2] + "\",\"email\":\"" + parts[3] + "\"}");
            }

            // ── USERS (admin) ──────────────────────────────────────────────
            case "CHAT.SELECT_USERS": {
                List<String> users = UserDao.selectAll();
                ArrayNode array = dataMapper.createArrayNode();
                for (String u : users) {
                    String[] p = u.split("\\|");
                    array.addObject()
                            .put("id",    Integer.parseInt(p[0]))
                            .put("prenom",p[1])
                            .put("nom",   p[2])
                            .put("email", p[3])
                            .put("role",  p[4]);
                }
                return new Response(requete.getRequestId(), dataMapper.writeValueAsString(array));
            }
            case "CHAT.INSERT_USER": {
                UserDto dto = dataMapper.readValue(corps, UserDto.class);
                String status = UserDao.insert(dto.prenom, dto.nom, dto.email, dto.role);
                if ("DUPLICATE".equals(status)) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"Email deja utilise\"}");
                }
                if (status.startsWith("ERROR:")) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"" + status.substring(6) + "\"}");
                }
                

                return new Response(requete.getRequestId(),
                        "{\"message\":\"Utilisateur cree : " + dto.prenom + " " + dto.nom + "\"}");
            }
            case "CHAT.UPDATE_USER": {
                UserDto dto = dataMapper.readValue(corps, UserDto.class);
                String status = UserDao.update(dto.id, dto.prenom, dto.nom, dto.email, dto.role);
                if ("DUPLICATE".equals(status)) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"Email deja utilise par un autre utilisateur\"}");
                }
                if ("NOT_FOUND".equals(status)) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"Utilisateur non trouve\"}");
                }
                if (status.startsWith("ERROR:")) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"" + status.substring(6) + "\"}");
                }
                return new Response(requete.getRequestId(),
                        "{\"message\":\"Utilisateur modifie : " + dto.nom + "\"}");
            }
            case "CHAT.DELETE_USER": {
                DeleteDto dto = dataMapper.readValue(corps, DeleteDto.class);
                String status = UserDao.delete(dto.id);
                if ("NOT_FOUND".equals(status)) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"Utilisateur non trouve\"}");
                }
                if (status.startsWith("ERROR:")) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"" + status.substring(6) + "\"}");
                }
                return new Response(requete.getRequestId(),
                        "{\"message\":\"Utilisateur supprime\"}");
            }

            // ── COUNT CAPTEURS ACTIFS ─────────────────────────────────────
            case "CHAT.COUNT_CAPTEURS": {
                int nb = CapteurDao.countActifs();
                return new Response(requete.getRequestId(),
                        "{\"nb\":" + nb + "}");
            }

            // ── PARCELLES ─────────────────────────────────────────────────
            case "CHAT.SELECT_PARCELLES": {
                List<String> parcelles = ParcelleDao.selectAll();
                ArrayNode array = dataMapper.createArrayNode();
                for (String row : parcelles) {
                    String[] p = row.split("\\|");
                    array.addObject()
                            .put("id",         Integer.parseInt(p[0]))
                            .put("nom",        p[1])
                            .put("surface",    Double.parseDouble(p[2]))
                            .put("type_sol",   p[3])
                            .put("nb_alertes", Integer.parseInt(p[4]));
                }
                return new Response(requete.getRequestId(), dataMapper.writeValueAsString(array));
            }
            case "CHAT.SELECT_PARCELLE_DETAIL": {
                ParcelleIdDto dto = dataMapper.readValue(corps, ParcelleIdDto.class);
                String detail = ParcelleDao.detail(dto.id);
                if (detail.isEmpty()) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"Parcelle non trouvee\"}");
                }
                String[] p = detail.split("\\|plantes:");
                String[] infos = p[0].split("\\|");
                String plantes = p.length > 1 ? p[1].replaceAll(",$", "") : "";
                return new Response(requete.getRequestId(),
                        "{\"id\":" + infos[0]
                                + ",\"nom\":\"" + infos[1] + "\""
                                + ",\"surface\":" + infos[2]
                                + ",\"type_sol\":\"" + infos[3] + "\""
                                + ",\"date_plantation\":\"" + infos[4] + "\""
                                + ",\"plantes\":\"" + plantes + "\"}");
            }
            case "CHAT.DELETE_PARCELLE": {
                ParcelleIdDto dto = dataMapper.readValue(corps, ParcelleIdDto.class);
                int lignes = ParcelleDao.delete(dto.id);
                return new Response(requete.getRequestId(),
                        "{\"message\":\"" + lignes + " parcelle(s) supprimee(s).\"}");
            }
            case "CHAT.INSERT_PARCELLE": {
                ParcelleDto dto = dataMapper.readValue(corps, ParcelleDto.class);
                String status = ParcelleDao.insert(dto.nom, dto.surface, dto.type_sol, dto.date_plantation, dto.id_jardin);
                if (status.startsWith("ERROR:")) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"" + status.substring(6) + "\"}");
                }
                return new Response(requete.getRequestId(),
                        "{\"message\":\"Parcelle creee : " + dto.nom + "\"}");
            }
            case "CHAT.UPDATE_PARCELLE": {
                ParcelleDto dto = dataMapper.readValue(corps, ParcelleDto.class);
                String status = ParcelleDao.update(dto.id, dto.nom, dto.surface, dto.type_sol);
                if ("NOT_FOUND".equals(status)) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"Parcelle non trouvee\"}");
                }
                if (status.startsWith("ERROR:")) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"" + status.substring(6) + "\"}");
                }
                return new Response(requete.getRequestId(),
                        "{\"message\":\"Parcelle modifiee : " + dto.nom + "\"}");
            }

            // ── CAPTEURS ──────────────────────────────────────────────────
            case "CHAT.SELECT_CAPTEURS_PARCELLE": {
                ParcelleIdDto dto = dataMapper.readValue(corps, ParcelleIdDto.class);
                List<String> capteurs = CapteurDao.selectByParcelle(dto.id);
                ArrayNode array = dataMapper.createArrayNode();
                for (String row : capteurs) {
                    String[] c = row.split("\\|");
                    array.addObject()
                            .put("id",         Integer.parseInt(c[0]))
                            .put("reference",  c[1])
                            .put("type",       c[2])
                            .put("modele",     c[3])
                            .put("actif",      Boolean.parseBoolean(c[4]))
                            .put("seuil_min",  Double.parseDouble(c[5]))
                            .put("seuil_max",  Double.parseDouble(c[6]));
                }
                return new Response(requete.getRequestId(), dataMapper.writeValueAsString(array));
            }
            case "CHAT.UPDATE_SEUIL": {
                SeuilDto dto = dataMapper.readValue(corps, SeuilDto.class);
                int lignes = CapteurDao.updateSeuil(dto.id_capteur, dto.valeur_min, dto.valeur_max);
                return new Response(requete.getRequestId(),
                        "{\"message\":\"" + lignes + " seuil(s) mis a jour.\"}");
            }

            // ── CAPTEURS CRUD ─────────────────────────────────────────────
            case "CHAT.AJOUTER_CAPTEUR_AVEC_SEUIL": {
                CapteurDto dto = dataMapper.readValue(corps, CapteurDto.class);
                if (dto.seuil_min > dto.seuil_max) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"Le seuil minimum ne peut pas être supérieur au seuil maximum\"}");
                }
                String status = CapteurDao.insertWithSeuil(dto.reference, dto.type, dto.modele, dto.actif,
                                                   dto.id_parcelle, dto.seuil_min, dto.seuil_max);
                if ("PARCELLE_NOT_FOUND".equals(status)) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"Parcelle non trouvee\"}");
                }
                if (status.startsWith("ERROR:")) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"" + status.substring(6) + "\"}");
                }
                return new Response(requete.getRequestId(),
                        "{\"message\":\"Capteur cree : " + dto.reference + "\"}");
            }
            case "CHAT.DELETE_CAPTEUR": {
                DeleteDto dto = dataMapper.readValue(corps, DeleteDto.class);
                String status = CapteurDao.delete(dto.id);
                if ("NOT_FOUND".equals(status)) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"Capteur non trouve\"}");
                }
                if (status.startsWith("ERROR:")) {
                    return new Response(requete.getRequestId(),
                            "{\"error\":\"" + status.substring(6) + "\"}");
                }
                return new Response(requete.getRequestId(),
                        "{\"message\":\"Capteur supprime\"}");
            }

            // ── ABONNEMENTS ────────────────────────────────────────────────
            case "CHAT.SABONNER": {
                LoginDto dto = dataMapper.readValue(corps, LoginDto.class);
                AbonneDao.sabonner(dto.email);
                return new Response(requete.getRequestId(),
                        "{\"message\":\"Abonné(e) aux notifications IA\"}");
            }
            case "CHAT.DESABONNER": {
                LoginDto dto = dataMapper.readValue(corps, LoginDto.class);
                AbonneDao.desabonner(dto.email);
                return new Response(requete.getRequestId(),
                        "{\"message\":\"Désabonné des notifications\"}");
            }
            case "CHAT.ABONNES_COUNT": {
                List<String> abonnes = AbonneDao.getAbonnesActifs();
                return new Response(requete.getRequestId(),
                        "{\"nb\":" + abonnes.size() + ",\"emails\":" + dataMapper.writeValueAsString(abonnes) + "}");
            }

            // ── HELLO / SHUTDOWN (existant) ────────────────────────────────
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

    // ── DTOs internes ──────────────────────────────────────────────────────
    public static class PlantDto      { public String name; public String species; }
    public static class DeleteDto     { public int id; }
    public static class LoginDto      { public String email; }
    public static class ParcelleIdDto { public int id; }
    public static class SeuilDto      { public int id_capteur; public double valeur_min; public double valeur_max; }
    public static class VoidDto       { }  // Pour les commandes sans paramètre
    public static class UserDto       { public int id; public String prenom; public String nom; public String email; public String role; }
    public static class ParcelleDto   { public int id; public String nom; public double surface; public String type_sol; public String date_plantation; public int id_jardin; }
    public static class CapteurDto    { public String reference; public String type; public String modele; public boolean actif; public int id_parcelle; public double seuil_min; public double seuil_max; }
}