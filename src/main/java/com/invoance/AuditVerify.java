package com.invoance;

import com.invoance.internal.AuditCanonical;
import com.invoance.internal.Crypto;
import com.invoance.model.AuditVerifyResult;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Offline, client-side signature verification for audit events.
 *
 * <p>Reconstructs the canonical signed bytes from an event returned by the API
 * and checks the Ed25519 signature using the JDK's built-in Ed25519 support.
 *
 * <p>Trust note: by default this verifies against the key embedded in the event
 * ({@code signing_public_key}), which proves the payload is internally consistent
 * with that key. For a real tamper guarantee, pass the tenant's registered
 * public key.
 */
public final class AuditVerify {

    private AuditVerify() {}

    /** Verify with the key embedded in the event. */
    public static AuditVerifyResult verifyAuditEvent(Map<String, Object> event) {
        return verifyAuditEvent(event, null);
    }

    /**
     * Verify one audit event's signature offline.
     *
     * @param event     the raw event object (as returned by the API)
     * @param publicKey optional pinned public key as lowercase-hex; {@code null}
     *                  to use the key embedded in the event
     */
    public static AuditVerifyResult verifyAuditEvent(Map<String, Object> event, String publicKey) {
        String keySource = publicKey != null ? "pinned" : "event";

        Object eventId = event.get("id");
        if (eventId == null) {
            eventId = event.get("event_id");
        }

        LinkedHashMap<String, Object> signedInput = new LinkedHashMap<>();
        signedInput.put("org_id", event.get("org_id"));
        signedInput.put("event_id", eventId);
        signedInput.put("seq", event.get("seq"));
        signedInput.put("ingested_at", event.get("ingested_at"));
        signedInput.put("action", event.get("action"));
        signedInput.put("occurred_at", event.get("occurred_at"));
        signedInput.put("actor", event.get("actor"));
        signedInput.put("targets", event.get("targets"));
        if (event.get("context") != null) {
            signedInput.put("context", event.get("context"));
        }
        if (event.get("metadata") != null) {
            signedInput.put("metadata", event.get("metadata"));
        }

        byte[] canonical;
        try {
            canonical = AuditCanonical.canonicalAuditBytes(signedInput);
        } catch (RuntimeException e) {
            return new AuditVerifyResult(false, "canonicalization_failed", "", keySource);
        }

        String recomputed = AuditCanonical.payloadHashHex(canonical);

        Object payloadHash = event.get("payload_hash");
        if (payloadHash != null && !recomputed.equals(payloadHash)) {
            return new AuditVerifyResult(false, "payload_hash_mismatch", recomputed, keySource);
        }

        String key = publicKey != null ? publicKey : asString(event.get("signing_public_key"));
        if (key == null || key.isEmpty()) {
            return new AuditVerifyResult(false, "no_public_key", recomputed, keySource);
        }

        Object signature = event.get("signature");
        if (signature == null || (signature instanceof String && ((String) signature).isEmpty())) {
            return new AuditVerifyResult(false, "no_signature", recomputed, keySource);
        }

        boolean ok = Crypto.ed25519Verify(
                canonical,
                Crypto.hexToBytes((String) signature),
                Crypto.hexToBytes(key));

        return ok
                ? new AuditVerifyResult(true, null, recomputed, keySource)
                : new AuditVerifyResult(false, "signature_invalid", recomputed, keySource);
    }

    private static String asString(Object o) {
        return o == null ? null : o.toString();
    }
}
