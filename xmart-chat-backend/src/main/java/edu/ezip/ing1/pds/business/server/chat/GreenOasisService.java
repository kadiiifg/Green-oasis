package edu.ezip.ing1.pds.business.server.chat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ezip.ing1.pds.backend.database.AlerteDao;
import edu.ezip.ing1.pds.backend.database.CapteurDao;
import edu.ezip.ing1.pds.backend.database.ParcelleDao;
import edu.ezip.ing1.pds.backend.database.PlanteDao;
import edu.ezip.ing1.pds.backend.database.UserDao;
import edu.ezip.ing1.pds.backend.request.Request;
import edu.ezip.ing1.pds.backend.request.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

public class GreenOasisService {

    private final Logger logger = LoggerFactory.getLogger(GreenOasisService.class);
    private final ObjectMapper mapper = new ObjectMapper();

    public GreenOasisService() {
    }

    public Response handleChatRequest(Request request, String serviceRequest) throws IOException {
        logger.info("Handling command: {}", serviceRequest);
        switch (serviceRequest) {
            case "LOGIN":
                return login(request);
            case "INSERT_USER":
                return insertUser(request);
            case "GET_USER_PARCELLES":
                return getUserParcelles(request);
            case "GET_PARCELLE_DETAIL":
                return getParcelleDetail(request);
            case "CREATE_PARCELLE":
                return createParcelle(request);
            case "DELETE_PARCELLE":
                return deleteParcelle(request);
            case "ADD_PLANT":
                return addPlant(request);
            case "REMOVE_PLANT":
                return removePlant(request);
            case "GET_ALL_PLANTS":
                return getAllPlants(request);
            case "CREATE_PLANT":
                return createPlant(request);
            case "GET_ALERTES":
                return getAlertes(request);
            case "RESOUDRE_ALERTE":
                return resoudreAlerte(request);
            case "CREER_ALERTE":
                return creerAlerte(request);
            default:
                return error(request, "Unknown command: " + serviceRequest);
        }
    }

    private Response login(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        String email = body.get("email").asText();
        String password = body.get("password").asText();

        String result = UserDao.login(email, password);
        if (result == null) {
            return error(request, "Invalid email or password");
        }
        String[] parts = result.split("\\|");
        String json = "{\"id\":" + parts[0]
                + ",\"prenom\":\"" + parts[1] + "\""
                + ",\"nom\":\"" + parts[2] + "\""
                + ",\"email\":\"" + parts[3] + "\"}";
        return new Response(request.getRequestId(), json);
    }

    private Response insertUser(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        String prenom = body.get("prenom").asText();
        String nom = body.get("nom").asText();
        String email = body.get("email").asText();
        String password = body.get("password").asText();

        String result = UserDao.insert(prenom, nom, email, password);
        if ("OK".equals(result)) {
            return new Response(request.getRequestId(), "{\"message\":\"User created\"}");
        } else if ("DUPLICATE".equals(result)) {
            return error(request, "Email already used");
        }
        return error(request, result);
    }

    private Response getUserParcelles(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        int userId = body.get("userId").asInt();

        List<String> parcelles = ParcelleDao.selectByUser(userId);
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < parcelles.size(); i++) {
            if (i > 0) json.append(",");
            json.append("\"").append(parcelles.get(i)).append("\"");
        }
        json.append("]");
        return new Response(request.getRequestId(), json.toString());
    }

    private Response getParcelleDetail(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        int id = body.get("id").asInt();

        String detail = ParcelleDao.detail(id);
        if (detail == null) {
            return error(request, "Parcelle not found");
        }
        return new Response(request.getRequestId(), detail);
    }

    private Response createParcelle(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        int userId = body.get("userId").asInt();
        String nom = body.get("nom").asText();
        double surface = body.get("surface").asDouble();
        String typeSol = body.get("typeSol").asText();
        String adresse = body.get("adresse").asText();
        String capteurType = body.get("capteurType").asText();
        double seuilMin = body.get("seuilMin").asDouble();
        double seuilMax = body.get("seuilMax").asDouble();

        if (seuilMin >= seuilMax) {
            return error(request, "seuilMin must be lower than seuilMax");
        }

        String result = ParcelleDao.insert(nom, surface, typeSol, adresse, userId);
        if (result.startsWith("ERROR")) {
            return error(request, result);
        }
        int parcelleId = Integer.parseInt(result);
        CapteurDao.insert(parcelleId, capteurType, seuilMin, seuilMax);
        return new Response(request.getRequestId(), "{\"message\":\"Parcelle created\",\"id\":" + parcelleId + "}");
    }

    private Response deleteParcelle(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        int id = body.get("id").asInt();

        int rows = ParcelleDao.delete(id);
        if (rows == 0) {
            return error(request, "Parcelle not found");
        }
        return new Response(request.getRequestId(), "{\"message\":\"Parcelle deleted\"}");
    }

    private Response addPlant(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        int parcelleId = body.get("parcelleId").asInt();
        int planteId = body.get("planteId").asInt();

        String result = ParcelleDao.addPlant(parcelleId, planteId);
        if (result.startsWith("ERROR:")) {
            return error(request, result.substring(6));
        }
        return new Response(request.getRequestId(), "{\"message\":\"Plant added\"}");
    }

    private Response removePlant(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        int parcelleId = body.get("parcelleId").asInt();
        int planteId = body.get("planteId").asInt();

        ParcelleDao.removePlant(parcelleId, planteId);
        return new Response(request.getRequestId(), "{\"message\":\"Plant removed\"}");
    }

    private Response getAllPlants(Request request) {
        List<String> plantes = PlanteDao.selectAll();
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < plantes.size(); i++) {
            if (i > 0) json.append(",");
            String[] parts = plantes.get(i).split("\\|");
            json.append("{\"id\":").append(parts[0])
                    .append(",\"nom\":\"").append(parts[1])
                    .append("\",\"espece\":\"").append(parts[2]).append("\"}");
        }
        json.append("]");
        return new Response(request.getRequestId(), json.toString());
    }

    private Response createPlant(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        String nom = body.get("nom").asText();
        String espece = body.get("espece").asText();

        PlanteDao.insert(nom, espece);
        return new Response(request.getRequestId(), "{\"message\":\"Plant created\"}");
    }

    private Response getAlertes(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        int id = body.get("id").asInt();

        List<AlerteDao.Alerte> alertes = AlerteDao.selectByParcelle(id);
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < alertes.size(); i++) {
            if (i > 0) json.append(",");
            AlerteDao.Alerte a = alertes.get(i);
            json.append("{\"id\":").append(a.id)
                    .append(",\"capteurId\":").append(a.capteurId)
                    .append(",\"message\":\"").append(a.message.replace("\"", "\\\""))
                    .append("\",\"dateAlerte\":\"").append(a.dateAlerte).append("\"}");
        }
        json.append("]");
        return new Response(request.getRequestId(), json.toString());
    }

    private Response resoudreAlerte(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        int idAlerte = body.get("idAlerte").asInt();

        int rows = AlerteDao.delete(idAlerte);
        if (rows == 0) {
            return error(request, "Alerte not found");
        }
        return new Response(request.getRequestId(), "{\"message\":\"Alerte resolue\"}");
    }

    private Response creerAlerte(Request request) throws IOException {
        JsonNode body = mapper.readTree(request.getRequestBody());
        int parcelleId = body.get("parcelleId").asInt();
        String message = body.get("message").asText();

        logger.info("CREER_ALERTE: parcelleId={}, message={}", parcelleId, message);

        CapteurDao.Capteur capteur = CapteurDao.selectByParcelle(parcelleId);
        if (capteur == null) {
            logger.error("No capteur found for parcelle {}", parcelleId);
            return error(request, "No capteur found for this parcelle");
        }
        
        logger.info("Capteur found: id={}, type={}", capteur.id, capteur.type);
        AlerteDao.insert(capteur.id, parcelleId, message);
        logger.info("Alerte created successfully");
        return new Response(request.getRequestId(), "{\"message\":\"Alerte creee\"}");
    }

    private Response error(Request request, String message) {
        return new Response(request.getRequestId(), "{\"error\":\"" + message + "\"}");
    }
}
