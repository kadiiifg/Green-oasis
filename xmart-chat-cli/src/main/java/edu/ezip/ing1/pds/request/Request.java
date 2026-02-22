package edu.ezip.ing1.pds.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

//
@JsonRootName(value = "request")
public class Request {

    @JsonProperty("request_id")
    public String requestId;

    @JsonProperty("request_order")
    public String requestOrder;

    @JsonProperty("request_body")
    public String requestBody;

    @Override
    public String toString() {
        return "Request{requestId='" + requestId + "', requestOrder='" + requestOrder + "'}";
    }
}
