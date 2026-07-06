package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class TraceDetail {
    @JsonProperty("trace_id") public String traceId;
    @JsonProperty("label") public String label;
    @JsonProperty("status") public String status;
    @JsonProperty("event_count") public Integer eventCount;
    @JsonProperty("created_at") public String createdAt;
    @JsonProperty("sealed_at") public String sealedAt;
    @JsonProperty("composite_hash") public String compositeHash;
    @JsonProperty("seal_event_id") public String sealEventId;
    @JsonProperty("metadata") public Map<String, Object> metadata;
    @JsonProperty("events") public List<TraceEventSummary> events;
    @JsonProperty("event_page") public int eventPage;
    @JsonProperty("event_limit") public int eventLimit;
    @JsonProperty("event_total") public long eventTotal;
    @JsonProperty("event_has_more") public boolean eventHasMore;
}
