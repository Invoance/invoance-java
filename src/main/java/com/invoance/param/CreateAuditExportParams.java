package com.invoance.param;

import java.util.Map;

/** Parameters for {@code client.audit().exports().create(...)}. {@code format} ∈ {@code csv|ndjson}. */
public final class CreateAuditExportParams {
    public final String organizationId;
    public final String format;
    public final Map<String, Object> filters;

    private CreateAuditExportParams(Builder b) {
        this.organizationId = b.organizationId;
        this.format = b.format;
        this.filters = b.filters;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String organizationId;
        private String format;
        private Map<String, Object> filters;

        public Builder organizationId(String v) { this.organizationId = v; return this; }
        public Builder format(String v) { this.format = v; return this; }
        public Builder filters(Map<String, Object> v) { this.filters = v; return this; }

        public CreateAuditExportParams build() {
            return new CreateAuditExportParams(this);
        }
    }
}
