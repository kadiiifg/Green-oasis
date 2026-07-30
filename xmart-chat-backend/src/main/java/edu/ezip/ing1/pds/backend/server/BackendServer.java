package edu.ezip.ing1.pds.backend.server;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ArrayNode;
import edu.ezip.ing1.pds.backend.database.*;
import edu.ezip.ing1.pds.backend.request.Request;
import edu.ezip.ing1.pds.backend.request.Response;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class BackendServer {
    private final int port;
    private final ObjectMapper readerMapper;
    private final ObjectMapper writerMapper;
    private final ObjectMapper dataMapper;

    public BackendServer(int port) {
        this.port = port;
        this.readerMapper = new ObjectMapper();
        this.readerMapper.configure(DeserializationFeature.UNWRAP_ROOT_VALUE, true);
        this.writerMapper = new ObjectMapper();
        this.writerMapper.configure(SerializationFeature.WRAP_ROOT_VALUE, true);
        this.dataMapper = new ObjectMapper();
    }

    public void start() throws IOException {
        System.out.println("=== Green Oasis Server started on port " + port + " ===");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                System.out.println("Waiting for client...");
                Socket client = serverSocket.accept();
                System.out.println("Client connected: " + client.getInetAddress());

                InputStream peek = client.getInputStream();
                final Socket clientFinal = client;
                new Thread(() -> {
                    try {
                        int firstByte = peek.read();
                        if (firstByte == 'G') {
                            System.out.println("[WS] WebSocket connection detected");
                            new WebRequestHandler(clientFinal, this, firstByte).handle();
                        } else {
                            System.out.println("[TCP] TCP connection detected");
                            handleTCP(clientFinal, firstByte);
                        }
                    } catch (Exception e) {
                        System.err.println("Error detecting connection: " + e.getMessage());
                    }
                }).start();
            }
        }
    }

    private void handleTCP(Socket client, int firstByte) {
        try (
            DataInputStream dis = new DataInputStream(client.getInputStream());
            DataOutputStream dos = new DataOutputStream(client.getOutputStream())
        ) {
            int b2 = dis.read();
            int b3 = dis.read();
            int b4 = dis.read();
            int size = (firstByte << 24) | (b2 << 16) | (b3 << 8) | b4;

            byte[] data = new byte[size];
            dis.readFully(data);
            String json = new String(data, "UTF-8");
            System.out.println("TCP request: " + json);

            Request request = readerMapper.readValue(json, Request.class);
            Response response = processCommand(request);

            String jsonResponse = writerMapper.writeValueAsString(response);
            byte[] responseBytes = jsonResponse.getBytes("UTF-8");
            dos.writeInt(responseBytes.length);
            dos.write(responseBytes);
            dos.flush();

        } catch (Exception e) {
            System.err.println("TCP client error: " + e.getMessage());
        } finally {
            try { client.close(); } catch (IOException ignored) {}
        }
    }

    public Response processCommand(Request request) throws Exception {
        String command = request.getRequestOrder();
        String body = cleanBody(request.getRequestBody());

        switch (command) {
            // ── USERS ──────────────────────────────────────
            case "CHAT.LOGIN": {
                LoginDto dto = dataMapper.readValue(body, LoginDto.class);
                String result = UserDao.login(dto.email, dto.password);
                if (result == null) {
                    return new Response(request.getRequestId(), "{\"error\":\"Invalid email or password\"}");
                }
                String[] parts = result.split("\\|");
                return new Response(request.getRequestId(),
                    "{\"id\":" + parts[0] + ",\"prenom\":\"" + parts[1] + "\",\"nom\":\"" + parts[2] + "\",\"email\":\"" + parts[3] + "\"}");
            }

            case "CHAT.INSERT_USER": {
                UserDto dto = dataMapper.readValue(body, UserDto.class);
                String status = UserDao.insert(dto.prenom, dto.nom, dto.email, dto.password);
                if ("DUPLICATE".equals(status)) {
                    return new Response(request.getRequestId(), "{\"error\":\"Email already used\"}");
                }
                return new Response(request.getRequestId(), "{\"message\":\"User created successfully\"}");
            }

            // ── PARCELLES ──────────────────────────────────
            case "CHAT.GET_USER_PARCELLES": {
                UserIdDto dto = dataMapper.readValue(body, UserIdDto.class);
                List<String> parcelles = ParcelleDao.selectByUser(dto.userId);
                // ✅ CORRECTION : convertir la liste en JSON
                return new Response(request.getRequestId(), dataMapper.writeValueAsString(parcelles));
            }

            case "CHAT.GET_PARCELLE_DETAIL": {
                ParcelleIdDto dto = dataMapper.readValue(body, ParcelleIdDto.class);
                String detail = ParcelleDao.detail(dto.id);
                if (detail == null || detail.isEmpty()) {
                    return new Response(request.getRequestId(), "{\"error\":\"Parcelle not found\"}");
                }
                return new Response(request.getRequestId(), detail);
            }

            case "CHAT.CREATE_PARCELLE": {
                CreateParcelleDto dto = dataMapper.readValue(body, CreateParcelleDto.class);
                String result = ParcelleDao.insert(dto.nom, dto.surface, dto.typeSol, dto.adresse, dto.userId);
                if (result.startsWith("ERROR")) {
                    return new Response(request.getRequestId(), "{\"error\":\"" + result + "\"}");
                }
                // ✅ CORRECTION : convertir String en int
                int parcelleId = Integer.parseInt(result);
                CapteurDao.insert(parcelleId, dto.capteurType, dto.seuilMin, dto.seuilMax);
                return new Response(request.getRequestId(), "{\"message\":\"Parcelle created successfully\",\"id\":" + parcelleId + "}");
            }

            case "CHAT.DELETE_PARCELLE": {
                ParcelleIdDto dto = dataMapper.readValue(body, ParcelleIdDto.class);
                int rows = ParcelleDao.delete(dto.id);
                if (rows == 0) {
                    return new Response(request.getRequestId(), "{\"error\":\"Parcelle not found\"}");
                }
                return new Response(request.getRequestId(), "{\"message\":\"Parcelle deleted successfully\"}");
            }

            case "CHAT.ADD_PLANT": {
                AddPlantDto dto = dataMapper.readValue(body, AddPlantDto.class);
                ParcelleDao.addPlant(dto.parcelleId, dto.planteId);
                return new Response(request.getRequestId(), "{\"message\":\"Plant added successfully\"}");
            }

            case "CHAT.REMOVE_PLANT": {
                RemovePlantDto dto = dataMapper.readValue(body, RemovePlantDto.class);
                ParcelleDao.removePlant(dto.parcelleId, dto.planteId);
                return new Response(request.getRequestId(), "{\"message\":\"Plant removed successfully\"}");
            }

            // ── PLANTES ────────────────────────────────────
            case "CHAT.GET_ALL_PLANTS": {
                List<String> plantes = PlanteDao.selectAll();
                ArrayNode array = dataMapper.createArrayNode();
                for (String p : plantes) {
                    String[] parts = p.split("\\|");
                    array.addObject()
                        .put("id", Integer.parseInt(parts[0]))
                        .put("nom", parts[1])
                        .put("espece", parts[2]);
                }
                return new Response(request.getRequestId(), dataMapper.writeValueAsString(array));
            }

            case "CHAT.CREATE_PLANT": {
                PlantDto dto = dataMapper.readValue(body, PlantDto.class);
                PlanteDao.insert(dto.nom, dto.espece);
                return new Response(request.getRequestId(), "{\"message\":\"Plant created successfully\"}");
            }

            // ── CAPTEURS ────────────────────────────────────
            case "CHAT.GET_ALERTES": {
                ParcelleIdDto dto = dataMapper.readValue(body, ParcelleIdDto.class);
                List<String> alertes = AlerteDao.selectByParcelle(dto.id);
                ArrayNode array = dataMapper.createArrayNode();
                for (String a : alertes) {
                    String[] parts = a.split("\\|");
                    array.addObject()
                        .put("id", Integer.parseInt(parts[0]))
                        .put("message", parts[1])
                        .put("date", parts[2]);
                }
                return new Response(request.getRequestId(), dataMapper.writeValueAsString(array));
            }

            case "CHAT.TRIGGER_ALERT": {
                TriggerAlertDto dto = dataMapper.readValue(body, TriggerAlertDto.class);
                CapteurDao.Capteur capteur = CapteurDao.selectByParcelle(dto.parcelleId);
                if (capteur == null) {
                    return new Response(request.getRequestId(), "{\"error\":\"No capteur found for this parcelle\"}");
                }
                AlerteDao.insert(capteur.id, dto.parcelleId, dto.message);
                return new Response(request.getRequestId(), "{\"message\":\"Alert triggered successfully\"}");
            }

            default:
                return new Response(request.getRequestId(), "{\"message\":\"Unknown command: " + command + "\"}");
        }
    }

    private String cleanBody(String body) {
        if (body == null) return "{}";
        String b = body.trim();
        if (b.startsWith("\"") && b.endsWith("\"")) {
            b = b.substring(1, b.length() - 1).replace("\\\"", "\"");
        }
        return b;
    }

    // ── DTOs internes ──────────────────────────────────────
    public static class LoginDto { public String email; public String password; }
    public static class UserDto { public String prenom; public String nom; public String email; public String password; }
    public static class UserIdDto { public int userId; }
    public static class ParcelleIdDto { public int id; }
    public static class CreateParcelleDto {
        public int userId;
        public String nom;
        public double surface;
        public String typeSol;
        public String adresse;
        public String capteurType;
        public double seuilMin;
        public double seuilMax;
    }
    public static class AddPlantDto { public int parcelleId; public int planteId; }
    public static class RemovePlantDto { public int parcelleId; public int planteId; }
    public static class PlantDto { public String nom; public String espece; }
    public static class TriggerAlertDto { public int parcelleId; public String message; }
}