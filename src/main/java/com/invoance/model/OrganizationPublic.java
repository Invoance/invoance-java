package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class OrganizationPublic {
    @JsonProperty("name") public String name;
    @JsonProperty("issuer_name") public String issuerName;
    @JsonProperty("primary_domain") public String primaryDomain;
    @JsonProperty("domain_verified") public boolean domainVerified;
    @JsonProperty("domain_verified_at") public String domainVerifiedAt;
    @JsonProperty("logo_url") public String logoUrl;
}
