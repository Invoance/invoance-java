package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class DocumentListItem {
    @JsonProperty("event_id") public String eventId;
    @JsonProperty("document_ref") public String documentRef;
    @JsonProperty("document_hash") public String documentHash;
    @JsonProperty("event_type") public String eventType;
    @JsonProperty("has_original") public boolean hasOriginal;
    @JsonProperty("created_at") public String createdAt;
}
