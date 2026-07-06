package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class AnchorDocumentResponse {
    @JsonProperty("event_id") public String eventId;
    @JsonProperty("created_at") public String createdAt;
    @JsonProperty("document_hash") public String documentHash;
    @JsonProperty("status") public String status;
}
