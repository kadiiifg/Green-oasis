package edu.ezip.ing1.pds.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

/**
 * Réponse reçue du backend.
 */
@JsonRootName(value = "response")
public class Response {

    @JsonProperty("request_id")
    public String requestId;

    @JsonProperty("response_body")
    public String responseBody;

    @Override
    public String toString() {
        return "Response{requestId='" + requestId + "', responseBody='" + responseBody + "'}";
    }
}
