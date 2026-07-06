package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class VerifyEventResponse {
    @JsonProperty("event_id") public String eventId;
    @JsonProperty("match_result") public boolean matchResult;
    @JsonProperty("matched_field") public String matchedField;
    @JsonProperty("anchored_hash") public String anchoredHash;
    @JsonProperty("submitted_hash") public String submittedHash;
    @JsonProperty("anchored_at") public String anchoredAt;
    @JsonProperty("method") public String method;
    @JsonProperty("organization") public OrganizationPublic organization;
}
