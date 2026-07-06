package com.invoance.param;

/** Parameters for {@code client.audit().orgs().create(...)}. */
public final class CreateAuditOrgParams {
    public final String organizationId;
    public final String name;

    private CreateAuditOrgParams(Builder b) {
        this.organizationId = b.organizationId;
        this.name = b.name;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String organizationId;
        private String name;

        public Builder organizationId(String v) { this.organizationId = v; return this; }
        public Builder name(String v) { this.name = v; return this; }

        public CreateAuditOrgParams build() {
            return new CreateAuditOrgParams(this);
        }
    }
}
