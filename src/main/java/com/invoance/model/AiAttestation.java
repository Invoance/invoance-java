package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class AiAttestation {
    @JsonProperty("attestation_id") public String attestationId;
    @JsonProperty("tenant_id") public String tenantId;
    @JsonProperty("attestation_type") public String attestationType;
    @JsonProperty("attestation_hash") public String attestationHash;
    @JsonProperty("input_hash") public String inputHash;
    @JsonProperty("output_hash") public String outputHash;
    @JsonProperty("signed_payload") public String signedPayload;
    @JsonProperty("signature") public String signature;
    @JsonProperty("public_key") public String publicKey;
    @JsonProperty("signature_alg") public String signatureAlg;
    @JsonProperty("model_provider") public String modelProvider;
    @JsonProperty("model_name") public String modelName;
    @JsonProperty("model_version") public String modelVersion;
    @JsonProperty("retention_policy") public String retentionPolicy;
    @JsonProperty("created_at") public String createdAt;
    @JsonProperty("organization") public OrganizationPublic organization;
}
