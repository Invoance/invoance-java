package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class DeleteTraceResponse {
    @JsonProperty("trace_id") public String traceId;
    @JsonProperty("deleted") public boolean deleted;
}
