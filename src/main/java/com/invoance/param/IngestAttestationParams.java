package com.invoance.param;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for {@code client.attestations().ingest(...)}.
 *
 * <p>{@code subject} carries well-known {@code userId}/{@code sessionId} plus any
 * extra tenant-specific keys; all become part of the attestation hash.
 */
public final class IngestAttestationParams {
    public final String type;
    public final String input;
    public final String output;
    public final String modelProvider;
    public final String modelName;
    public final String modelVersion;
    public final String userId;
    public final String sessionId;
    public final Map<String, Object> subjectExtra;
    public final String idempotencyKey;
    public final String traceId;

    private IngestAttestationParams(Builder b) {
        this.type = b.type;
        this.input = b.input;
        this.output = b.output;
        this.modelProvider = b.modelProvider;
        this.modelName = b.modelName;
        this.modelVersion = b.modelVersion;
        this.userId = b.userId;
        this.sessionId = b.sessionId;
        this.subjectExtra = b.subjectExtra;
        this.idempotencyKey = b.idempotencyKey;
        this.traceId = b.traceId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String type;
        private String input;
        private String output;
        private String modelProvider;
        private String modelName;
        private String modelVersion;
        private String userId;
        private String sessionId;
        private Map<String, Object> subjectExtra;
        private String idempotencyKey;
        private String traceId;

        public Builder type(String v) { this.type = v; return this; }
        public Builder input(String v) { this.input = v; return this; }
        public Builder output(String v) { this.output = v; return this; }
        public Builder modelProvider(String v) { this.modelProvider = v; return this; }
        public Builder modelName(String v) { this.modelName = v; return this; }
        public Builder modelVersion(String v) { this.modelVersion = v; return this; }
        public Builder userId(String v) { this.userId = v; return this; }
        public Builder sessionId(String v) { this.sessionId = v; return this; }

        /** Additional custom subject keys (e.g. {@code department}, {@code requestId}). */
        public Builder subjectExtra(Map<String, Object> v) { this.subjectExtra = v; return this; }

        public Builder subjectField(String key, Object value) {
            if (this.subjectExtra == null) {
                this.subjectExtra = new LinkedHashMap<>();
            }
            this.subjectExtra.put(key, value);
            return this;
        }

        public Builder idempotencyKey(String v) { this.idempotencyKey = v; return this; }
        public Builder traceId(String v) { this.traceId = v; return this; }

        public IngestAttestationParams build() {
            return new IngestAttestationParams(this);
        }
    }
}
