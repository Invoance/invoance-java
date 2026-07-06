package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class TraceProofEvent {
    @JsonProperty("event_id") public String eventId;
    @JsonProperty("event_type") public String eventType;
    @JsonProperty("payload") public Map<String, Object> payload;
    @JsonProperty("content_hash") public String contentHash;
    @JsonProperty("timestamp") public String timestamp;
    @JsonProperty("signature") public String signature;
    @JsonProperty("public_key") public String publicKey;
}
