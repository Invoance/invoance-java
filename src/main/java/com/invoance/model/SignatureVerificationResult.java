package com.invoance.model;

import java.util.Map;

/** Result of client-side Ed25519 signature verification of an attestation. */
public final class SignatureVerificationResult {
    private final boolean valid;
    private final String reason;
    private final AiAttestation attestation;
    private final Map<String, Object> signedData;

    public SignatureVerificationResult(
            boolean valid, String reason, AiAttestation attestation, Map<String, Object> signedData) {
        this.valid = valid;
        this.reason = reason;
        this.attestation = attestation;
        this.signedData = signedData;
    }

    /** Whether the signature is valid. */
    public boolean isValid() {
        return valid;
    }

    /** Human-readable reason if invalid, {@code null} if valid. */
    public String getReason() {
        return reason;
    }

    /** The attestation that was verified. */
    public AiAttestation getAttestation() {
        return attestation;
    }

    /** The parsed JSON covered by the signature, or {@code null} if not JSON. */
    public Map<String, Object> getSignedData() {
        return signedData;
    }
}
