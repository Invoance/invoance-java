package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class IngestEventResponse {
    @JsonProperty("event_id") public String eventId;
    @JsonProperty("ingested_at") public String ingestedAt;
}
