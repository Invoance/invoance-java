package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A returned audit-log event. Carries the signed fields plus any extra
 * server-added fields (captured in {@link #getExtra()}).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class AuditEvent {
    @JsonProperty("id") public String id;
    @JsonProperty("org_id") public String orgId;
    @JsonProperty("seq") public long seq;
    @JsonProperty("occurred_at") public String occurredAt;
    @JsonProperty("ingested_at") public String ingestedAt;
    @JsonProperty("action") public String action;
    @JsonProperty("actor") public Map<String, Object> actor;
    @JsonProperty("targets") public List<Map<String, Object>> targets;
    @JsonProperty("context") public Map<String, Object> context;
    @JsonProperty("metadata") public Map<String, Object> metadata;
    @JsonProperty("payload_hash") public String payloadHash;
    @JsonProperty("signature") public String signature;
    @JsonProperty("signing_public_key") public String signingPublicKey;

    private final Map<String, Object> extra = new LinkedHashMap<>();

    @JsonAnySetter
    public void setExtra(String key, Object value) {
        extra.put(key, value);
    }

    /** Any additional fields the server returned that aren't modeled above. */
    @JsonAnyGetter
    public Map<String, Object> getExtra() {
        return extra;
    }
}
