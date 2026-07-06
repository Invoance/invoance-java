package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class VerifyAttestationResponse {
    @JsonProperty("attestation_id") public String attestationId;
    @JsonProperty("match_result") public boolean matchResult;
    @JsonProperty("matched_field") public String matchedField;
    @JsonProperty("anchored_hash") public String anchoredHash;
    @JsonProperty("submitted_hash") public String submittedHash;
    @JsonProperty("anchored_at") public String anchoredAt;
    @JsonProperty("organization") public OrganizationPublic organization;
}
