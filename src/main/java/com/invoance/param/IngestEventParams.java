package com.invoance.param;

import java.util.Map;

/** Parameters for {@code client.events().ingest(...)}. */
public final class IngestEventParams {
    public final String eventType;
    public final Map<String, Object> payload;
    public final String eventTime;
    public final String idempotencyKey;
    public final String traceId;

    private IngestEventParams(Builder b) {
        this.eventType = b.eventType;
        this.payload = b.payload;
        this.eventTime = b.eventTime;
        this.idempotencyKey = b.idempotencyKey;
        this.traceId = b.traceId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String eventType;
        private Map<String, Object> payload;
        private String eventTime;
        private String idempotencyKey;
        private String traceId;

        public Builder eventType(String v) { this.eventType = v; return this; }
        public Builder payload(Map<String, Object> v) { this.payload = v; return this; }
        public Builder eventTime(String v) { this.eventTime = v; return this; }
        public Builder idempotencyKey(String v) { this.idempotencyKey = v; return this; }
        public Builder traceId(String v) { this.traceId = v; return this; }

        public IngestEventParams build() {
            return new IngestEventParams(this);
        }
    }
}
