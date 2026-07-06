package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class EventListItem {
    @JsonProperty("event_id") public String eventId;
    @JsonProperty("event_type") public String eventType;
    @JsonProperty("payload_hash") public String payloadHash;
    @JsonProperty("event_hash") public String eventHash;
    @JsonProperty("retention_policy") public String retentionPolicy;
    @JsonProperty("ingested_at") public String ingestedAt;
    @JsonProperty("event_time") public String eventTime;
    @JsonProperty("idempotency_key") public String idempotencyKey;
}
