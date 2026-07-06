package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class ComplianceEvent {
    @JsonProperty("event_id") public String eventId;
    @JsonProperty("tenant_id") public String tenantId;
    @JsonProperty("event_type") public String eventType;
    @JsonProperty("payload") public Map<String, Object> payload;
    @JsonProperty("event_time") public String eventTime;
    @JsonProperty("retention_policy") public String retentionPolicy;
    /** Not returned by every endpoint (e.g. the single-event GET omits it); may be null. */
    @JsonProperty("access_tier") public String accessTier;
    @JsonProperty("expires_at") public String expiresAt;
    @JsonProperty("api_key_id") public String apiKeyId;
    @JsonProperty("user_id") public String userId;
    @JsonProperty("ingested_at") public String ingestedAt;
    @JsonProperty("payload_hash") public String payloadHash;
    @JsonProperty("request_hash") public String requestHash;
    @JsonProperty("event_hash") public String eventHash;
    @JsonProperty("idempotency_key") public String idempotencyKey;
    @JsonProperty("organization") public OrganizationPublic organization;
}
