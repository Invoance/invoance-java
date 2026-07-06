package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class VerifyDocumentResponse {
    @JsonProperty("event_id") public String eventId;
    @JsonProperty("match_result") public boolean matchResult;
    @JsonProperty("document_ref") public String documentRef;
    @JsonProperty("anchored_hash") public String anchoredHash;
    @JsonProperty("submitted_hash") public String submittedHash;
    @JsonProperty("anchored_at") public String anchoredAt;
    @JsonProperty("organization") public OrganizationPublic organization;
}
