package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class TraceProofVerification {
    @JsonProperty("composite_hash_valid") public boolean compositeHashValid;
    @JsonProperty("all_signatures_valid") public boolean allSignaturesValid;
}
