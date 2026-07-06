package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class DocumentEvent {
    @JsonProperty("event_id") public String eventId;
    @JsonProperty("tenant_id") public String tenantId;
    @JsonProperty("document_ref") public String documentRef;
    @JsonProperty("document_hash") public String documentHash;
    @JsonProperty("signature_b64") public String signatureB64;
    @JsonProperty("signed_payload_b64") public String signedPayloadB64;
    @JsonProperty("public_key_b64") public String publicKeyB64;
    @JsonProperty("has_original") public boolean hasOriginal;
    @JsonProperty("metadata") public Map<String, Object> metadata;
    @JsonProperty("created_at") public String createdAt;
    @JsonProperty("organization") public OrganizationPublic organization;
}
