package com.invoance.model;

/** Outcome of {@link com.invoance.AuditVerify#verifyAuditEvent}. */
public final class AuditVerifyResult {
    private final boolean valid;
    private final String reason;
    private final String payloadHash;
    private final String keySource;

    public AuditVerifyResult(boolean valid, String reason, String payloadHash, String keySource) {
        this.valid = valid;
        this.reason = reason;
        this.payloadHash = payloadHash;
        this.keySource = keySource;
    }

    /** Whether the signature verified against the reconstructed canonical bytes. */
    public boolean isValid() {
        return valid;
    }

    /** Human-readable failure reason, or {@code null} when valid. */
    public String getReason() {
        return reason;
    }

    /** The recomputed {@code payload_hash} (lowercase hex). */
    public String getPayloadHash() {
        return payloadHash;
    }

    /** {@code "pinned"} when a public key was supplied, else {@code "event"}. */
    public String getKeySource() {
        return keySource;
    }
}
