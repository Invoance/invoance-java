package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class CreateTraceResponse {
    @JsonProperty("trace_id") public String traceId;
    @JsonProperty("status") public String status;
    @JsonProperty("created_at") public String createdAt;
    @JsonProperty("label") public String label;
}
