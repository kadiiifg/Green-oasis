package edu.ezip.ing1.pds.backend.request;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;

@JsonRootName("response")
public class Response {
    public String requestId;
    public String responseBody;

    public Response() {}

    public Response(String requestId, String responseBody) {
        this.requestId = requestId;
        this.responseBody = responseBody;
    }

    @JsonProperty("request_id")
    public String getRequestId() { return requestId; }

    @JsonProperty("response_body")
    @JsonRawValue
    public String getResponseBody() { return responseBody; }

    @JsonSetter("response_body")
    public void setBody(JsonNode responseBody) { this.responseBody = responseBody.toString(); }
}