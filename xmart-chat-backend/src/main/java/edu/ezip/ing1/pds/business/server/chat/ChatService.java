package edu.ezip.ing1.pds.business.server.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ezip.ing1.pds.backend.database.Create;
import edu.ezip.ing1.pds.backend.database.Delete;
import edu.ezip.ing1.pds.backend.database.Read;
import edu.ezip.ing1.pds.backend.request.Request;
import edu.ezip.ing1.pds.backend.request.Response;
import edu.ezip.ing1.pds.business.dto.AskHello;
import edu.ezip.ing1.pds.business.dto.HelloAnswer;
import edu.ezip.ing1.pds.business.dto.Shutdown;

import java.io.IOException;
import java.util.List;

public class ChatService {

    private enum ChatServiceRequest {
        HELLO,
        SHUTDOWN,
        SELECT_PLANTS,
        INSERT_PLANT,
        DELETE_PLANT
    }

    public ChatService() {
    }

    public Response handleChatRequest(Request request, String serviceRequest) throws IOException {
        Response response = null;
        ChatServiceRequest chatServiceRequest = ChatServiceRequest.valueOf(serviceRequest);
        switch (chatServiceRequest) {
            case HELLO:
                response = helloRequest(request);
                break;
            case SHUTDOWN:
                response = shutdownRequest(request);
                break;
            case SELECT_PLANTS:
                response = selectPlantsRequest(request);
                break;
            case INSERT_PLANT:
                response = insertPlantRequest(request);
                break;
            case DELETE_PLANT:
                response = deletePlantRequest(request);
                break;
            default:
                break;
        }
        return response;
    }

    // ---- HELLO ----
    private Response helloRequest(Request request) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        final AskHello hello = mapper.readValue(request.getRequestBody(), AskHello.class);
        String answer = String.format("Hello %s, vous avez envoyé : %s", hello.name, hello.body);
        final HelloAnswer helloAnswer = new HelloAnswer();
        helloAnswer.setMessage(answer);
        return new Response(request.getRequestId(), mapper.writeValueAsString(helloAnswer));
    }

    // ---- SHUTDOWN ----
    private Response shutdownRequest(Request request) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        final Shutdown shutdown = mapper.readValue(request.getRequestBody(), Shutdown.class);
        String answer = String.format("SHUTDOWN THE SERVER because of : %s", shutdown.getReason());
        final Shutdown shutdownAnswer = new Shutdown();
        shutdownAnswer.setReason(answer);
        return new Response(request.getRequestId(), mapper.writeValueAsString(shutdownAnswer));
    }

    // ---- SELECT (READ toutes les plantes) ----
    private Response selectPlantsRequest(Request request) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        List<String> plants = Read.getAllPlants();
        String jsonResult = mapper.writeValueAsString(plants);
        return new Response(request.getRequestId(), jsonResult);
    }

    // ---- INSERT (CREATE une plante) ----
    // request_body attendu : {"name":"Ficus","species":"Ficus elastica"}
    private Response insertPlantRequest(Request request) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        PlantDto plant = mapper.readValue(request.getRequestBody(), PlantDto.class);
        Create.insertPlant(plant.name, plant.species);
        String jsonResult = "{\"message\":\"Plante insérée : " + plant.name + "\"}";
        return new Response(request.getRequestId(), jsonResult);
    }

    // ---- DELETE (supprimer une plante par ID) ----
    // request_body attendu : {"id":1}
    private Response deletePlantRequest(Request request) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        DeleteDto dto = mapper.readValue(request.getRequestBody(), DeleteDto.class);
        int rows = Delete.deletePlantById(dto.id);
        String jsonResult = "{\"message\":\"" + rows + " plante(s) supprimée(s).\"}";
        return new Response(request.getRequestId(), jsonResult);
    }

    // DTOs internes pour INSERT et DELETE
    public static class PlantDto {
        public String name;
        public String species;
    }

    public static class DeleteDto {
        public int id;
    }
}
