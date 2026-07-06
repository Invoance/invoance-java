package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class TraceListItem {
    @JsonProperty("trace_id") public String traceId;
    @JsonProperty("label") public String label;
    @JsonProperty("status") public String status;
    @JsonProperty("event_count") public Integer eventCount;
    @JsonProperty("created_at") public String createdAt;
    @JsonProperty("sealed_at") public String sealedAt;
    @JsonProperty("composite_hash") public String compositeHash;
}
