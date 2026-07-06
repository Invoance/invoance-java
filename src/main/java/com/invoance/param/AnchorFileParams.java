package com.invoance.param;

import java.nio.file.Path;
import java.util.Map;

/**
 * Parameters for {@code client.documents().anchorFile(...)}. Supply exactly one
 * of {@code file} (path on disk) or {@code bytes} (in-memory content).
 */
public final class AnchorFileParams {
    public final Path file;
    public final byte[] bytes;
    public final String documentRef;
    public final String eventType;
    public final Map<String, Object> metadata;
    public final String idempotencyKey;
    public final boolean skipOriginal;
    public final String traceId;

    private AnchorFileParams(Builder b) {
        this.file = b.file;
        this.bytes = b.bytes;
        this.documentRef = b.documentRef;
        this.eventType = b.eventType;
        this.metadata = b.metadata;
        this.idempotencyKey = b.idempotencyKey;
        this.skipOriginal = b.skipOriginal;
        this.traceId = b.traceId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Path file;
        private byte[] bytes;
        private String documentRef;
        private String eventType;
        private Map<String, Object> metadata;
        private String idempotencyKey;
        private boolean skipOriginal;
        private String traceId;

        /** Path to a file on disk. {@code documentRef} defaults to its basename. */
        public Builder file(Path v) { this.file = v; return this; }
        public Builder file(String v) { this.file = Path.of(v); return this; }
        /** In-memory file content. */
        public Builder bytes(byte[] v) { this.bytes = v; return this; }
        public Builder documentRef(String v) { this.documentRef = v; return this; }
        public Builder eventType(String v) { this.eventType = v; return this; }
        public Builder metadata(Map<String, Object> v) { this.metadata = v; return this; }
        public Builder idempotencyKey(String v) { this.idempotencyKey = v; return this; }
        public Builder skipOriginal(boolean v) { this.skipOriginal = v; return this; }
        public Builder traceId(String v) { this.traceId = v; return this; }

        public AnchorFileParams build() {
            return new AnchorFileParams(this);
        }
    }
}
