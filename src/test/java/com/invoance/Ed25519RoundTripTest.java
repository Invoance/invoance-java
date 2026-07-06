package com.invoance;

import com.invoance.internal.AuditCanonical;
import com.invoance.internal.Crypto;
import com.invoance.model.AuditVerifyResult;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Generate an Ed25519 key, sign the canonical bytes, verify via the SDK path. */
class Ed25519RoundTripTest {

    private static Map<String, Object> baseEvent() {
        Map<String, Object> actor = new LinkedHashMap<>();
        actor.put("id", "u_1");
        Map<String, Object> ev = new LinkedHashMap<>();
        ev.put("id", "evt_1");
        ev.put("org_id", "aorg_1");
        ev.put("seq", 1);
        ev.put("ingested_at", "2026-01-01T00:00:00Z");
        ev.put("action", "thing.done");
        ev.put("occurred_at", "2026-01-01T00:00:00Z");
        ev.put("actor", actor);
        ev.put("targets", new ArrayList<>());
        return ev;
    }

    /** Extract the raw 32-byte Ed25519 public key from an X.509 SPKI encoding (last 32 bytes). */
    private static byte[] rawPublicKey(java.security.PublicKey pk) {
        byte[] spki = pk.getEncoded();
        byte[] raw = new byte[32];
        System.arraycopy(spki, spki.length - 32, raw, 0, 32);
        return raw;
    }

    private static byte[] sign(PrivateKey sk, byte[] message) throws Exception {
        Signature sig = Signature.getInstance("Ed25519");
        sig.initSign(sk);
        sig.update(message);
        return sig.sign();
    }

    @Test
    void validSignatureVerifies() throws Exception {
        KeyPair kp = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        byte[] rawPub = rawPublicKey(kp.getPublic());

        Map<String, Object> ev = baseEvent();
        byte[] canonical = AuditCanonical.canonicalAuditBytes(withEventId(ev));
        byte[] signature = sign(kp.getPrivate(), canonical);

        ev.put("payload_hash", AuditCanonical.payloadHashHex(canonical));
        ev.put("signature", Crypto.bytesToHex(signature));
        ev.put("signing_public_key", Crypto.bytesToHex(rawPub));

        AuditVerifyResult result = AuditVerify.verifyAuditEvent(ev);
        assertTrue(result.isValid());
        assertNull(result.getReason());
        assertEquals("event", result.getKeySource());
        assertEquals(AuditCanonical.payloadHashHex(canonical), result.getPayloadHash());
    }

    @Test
    void tamperedPayloadFailsHashCheck() throws Exception {
        KeyPair kp = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        byte[] rawPub = rawPublicKey(kp.getPublic());

        Map<String, Object> ev = baseEvent();
        byte[] canonical = AuditCanonical.canonicalAuditBytes(withEventId(ev));
        byte[] signature = sign(kp.getPrivate(), canonical);

        ev.put("payload_hash", "0".repeat(64)); // wrong hash
        ev.put("signature", Crypto.bytesToHex(signature));
        ev.put("signing_public_key", Crypto.bytesToHex(rawPub));

        AuditVerifyResult result = AuditVerify.verifyAuditEvent(ev);
        assertFalse(result.isValid());
        assertEquals("payload_hash_mismatch", result.getReason());
    }

    @Test
    void wrongKeyFailsSignature() throws Exception {
        KeyPair kp = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        KeyPair other = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();

        Map<String, Object> ev = baseEvent();
        byte[] canonical = AuditCanonical.canonicalAuditBytes(withEventId(ev));
        byte[] signature = sign(kp.getPrivate(), canonical);

        ev.put("signature", Crypto.bytesToHex(signature));
        ev.put("signing_public_key", Crypto.bytesToHex(rawPublicKey(other.getPublic())));

        AuditVerifyResult result = AuditVerify.verifyAuditEvent(ev);
        assertFalse(result.isValid());
        assertEquals("signature_invalid", result.getReason());
    }

    // The canonicalizer reads "event_id"; verifyAuditEvent maps "id" -> event_id.
    private static Map<String, Object> withEventId(Map<String, Object> ev) {
        Map<String, Object> copy = new LinkedHashMap<>(ev);
        copy.put("event_id", ev.get("id"));
        return copy;
    }
}
