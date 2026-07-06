package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class TraceProofBundle {
    @JsonProperty("version") public String version;
    @JsonProperty("trace_id") public String traceId;
    @JsonProperty("label") public String label;
    @JsonProperty("tenant_domain") public String tenantDomain;
    @JsonProperty("status") public String status;
    @JsonProperty("created_at") public String createdAt;
    @JsonProperty("sealed_at") public String sealedAt;
    @JsonProperty("composite_hash") public String compositeHash;
    @JsonProperty("event_count") public int eventCount;
    @JsonProperty("events") public List<TraceProofEvent> events;
    @JsonProperty("seal_event") public TraceProofSealEvent sealEvent;
    @JsonProperty("verification") public TraceProofVerification verification;
}
