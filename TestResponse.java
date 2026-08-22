import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ezip.ing1.pds.backend.request.Response;

public class TestResponse {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        Response r = new Response("req-1", "{\"id\":1,\"prenom\":\"Ilyas\"}");
        System.out.println(mapper.writeValueAsString(r));
    }
}
