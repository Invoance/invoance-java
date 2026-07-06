package com.invoance.param;

import java.util.Map;

/** Parameters for {@code client.documents().anchor(...)}. */
public final class AnchorDocumentParams {
    public final String documentHash;
    public final String documentRef;
    public final String eventType;
    public final String originalBytesB64;
    public final Map<String, Object> metadata;
    public final String idempotencyKey;
    public final String traceId;

    private AnchorDocumentParams(Builder b) {
        this.documentHash = b.documentHash;
        this.documentRef = b.documentRef;
        this.eventType = b.eventType;
        this.originalBytesB64 = b.originalBytesB64;
        this.metadata = b.metadata;
        this.idempotencyKey = b.idempotencyKey;
        this.traceId = b.traceId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String documentHash;
        private String documentRef;
        private String eventType;
        private String originalBytesB64;
        private Map<String, Object> metadata;
        private String idempotencyKey;
        private String traceId;

        public Builder documentHash(String v) { this.documentHash = v; return this; }
        public Builder documentRef(String v) { this.documentRef = v; return this; }
        public Builder eventType(String v) { this.eventType = v; return this; }
        public Builder originalBytesB64(String v) { this.originalBytesB64 = v; return this; }
        public Builder metadata(Map<String, Object> v) { this.metadata = v; return this; }
        public Builder idempotencyKey(String v) { this.idempotencyKey = v; return this; }
        public Builder traceId(String v) { this.traceId = v; return this; }

        public AnchorDocumentParams build() {
            return new AnchorDocumentParams(this);
        }
    }
}
