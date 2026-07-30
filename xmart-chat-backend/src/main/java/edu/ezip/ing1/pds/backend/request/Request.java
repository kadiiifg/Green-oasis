package edu.ezip.ing1.pds.backend.request;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;

@JsonRootName("request")
public class Request {
    public String requestId;
    private String requestOrder;
    private String requestBody;

    @JsonProperty("request_order")
    public void setRequestOrder(String requestOrder) { this.requestOrder = requestOrder; }

    @JsonSetter("request_body")
    public void setRequestBody(JsonNode requestBody) { this.requestBody = requestBody.toString(); }

    @JsonProperty("request_id")
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getRequestId() { return requestId; }
    public String getRequestOrder() { return requestOrder; }
    @JsonRawValue public String getRequestBody() { return requestBody; }
}