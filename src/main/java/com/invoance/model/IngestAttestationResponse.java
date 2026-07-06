package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class IngestAttestationResponse {
    @JsonProperty("attestation_id") public String attestationId;
    @JsonProperty("created_at") public String createdAt;
    @JsonProperty("input_hash") public String inputHash;
    @JsonProperty("output_hash") public String outputHash;
    @JsonProperty("payload_hash") public String payloadHash;
    @JsonProperty("status") public String status;
}
