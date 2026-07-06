package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class ListAuditEventsResponse {
    @JsonProperty("events") public List<AuditEvent> events;
    @JsonProperty("next_cursor") public String nextCursor;
}
