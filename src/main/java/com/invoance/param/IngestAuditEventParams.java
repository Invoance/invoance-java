package com.invoance.param;

import java.util.List;
import java.util.Map;

/** Parameters for {@code client.audit().events().ingest(...)}. */
public final class IngestAuditEventParams {
    public final String organizationId;
    public final String action;
    public final Map<String, Object> actor;
    public final String occurredAt;
    public final List<Map<String, Object>> targets;
    public final Map<String, Object> context;
    public final Map<String, Object> metadata;
    public final String idempotencyKey;

    private IngestAuditEventParams(Builder b) {
        this.organizationId = b.organizationId;
        this.action = b.action;
        this.actor = b.actor;
        this.occurredAt = b.occurredAt;
        this.targets = b.targets;
        this.context = b.context;
        this.metadata = b.metadata;
        this.idempotencyKey = b.idempotencyKey;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String organizationId;
        private String action;
        private Map<String, Object> actor;
        private String occurredAt;
        private List<Map<String, Object>> targets;
        private Map<String, Object> context;
        private Map<String, Object> metadata;
        private String idempotencyKey;

        public Builder organizationId(String v) { this.organizationId = v; return this; }
        public Builder action(String v) { this.action = v; return this; }
        public Builder actor(Map<String, Object> v) { this.actor = v; return this; }
        public Builder occurredAt(String v) { this.occurredAt = v; return this; }
        public Builder targets(List<Map<String, Object>> v) { this.targets = v; return this; }
        public Builder context(Map<String, Object> v) { this.context = v; return this; }
        public Builder metadata(Map<String, Object> v) { this.metadata = v; return this; }
        public Builder idempotencyKey(String v) { this.idempotencyKey = v; return this; }

        public IngestAuditEventParams build() {
            return new IngestAuditEventParams(this);
        }
    }
}
