package edu.ezip.ing1.pds.business.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName(value = "exchangeProhibited")
public class ExchangeProhibited {
    private String message;
    private String blockedContent;
    private String reason;

    public ExchangeProhibited() {
    }

    public ExchangeProhibited(String message, String blockedContent, String reason) {
        this.message = message;
        this.blockedContent = blockedContent;
        this.reason = reason;
    }

    @JsonProperty("message")
    public String getMessage() {
        return message;
    }

    @JsonProperty("message")
    public void setMessage(String message) {
        this.message = message;
    }

    @JsonProperty("blocked_content")
    public String getBlockedContent() {
        return blockedContent;
    }

    @JsonProperty("blocked_content")
    public void setBlockedContent(String blockedContent) {
        this.blockedContent = blockedContent;
    }

    @JsonProperty("reason")
    public String getReason() {
        return reason;
    }

    @JsonProperty("reason")
    public void setReason(String reason) {
        this.reason = reason;
    }

    @Override
    public String toString() {
        return "ExchangeProhibited{" +
                "message='" + message + '\'' +
                ", blockedContent='" + blockedContent + '\'' +
                ", reason='" + reason + '\'' +
                '}';
    }
}
