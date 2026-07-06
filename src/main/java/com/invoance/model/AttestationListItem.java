package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class AttestationListItem {
    @JsonProperty("attestation_id") public String attestationId;
    @JsonProperty("attestation_type") public String attestationType;
    @JsonProperty("attestation_hash") public String attestationHash;
    @JsonProperty("model_provider") public String modelProvider;
    @JsonProperty("model_name") public String modelName;
    @JsonProperty("retention_policy") public String retentionPolicy;
    @JsonProperty("created_at") public String createdAt;
}
