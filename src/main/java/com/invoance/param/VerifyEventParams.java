package com.invoance.param;

import java.util.Map;

/**
 * Parameters for {@code client.events().verify(...)}. Provide exactly one of
 * {@code payloadHash} (hex SHA-256) or {@code payload} (raw JSON object).
 */
public final class VerifyEventParams {
    public final String payloadHash;
    public final Map<String, Object> payload;

    private VerifyEventParams(Builder b) {
        this.payloadHash = b.payloadHash;
        this.payload = b.payload;
    }

    /** Verify against a precomputed payload hash. */
    public static VerifyEventParams ofPayloadHash(String payloadHash) {
        return builder().payloadHash(payloadHash).build();
    }

    /** Verify against a raw payload (server canonicalizes and hashes). */
    public static VerifyEventParams ofPayload(Map<String, Object> payload) {
        return builder().payload(payload).build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String payloadHash;
        private Map<String, Object> payload;

        public Builder payloadHash(String v) { this.payloadHash = v; return this; }
        public Builder payload(Map<String, Object> v) { this.payload = v; return this; }

        public VerifyEventParams build() {
            return new VerifyEventParams(this);
        }
    }
}
