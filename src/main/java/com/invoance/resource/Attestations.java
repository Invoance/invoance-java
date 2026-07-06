package com.invoance.resource;

import com.invoance.internal.Crypto;
import com.invoance.internal.Http;
import com.invoance.internal.Json;
import com.invoance.internal.Validate;
import com.invoance.model.AiAttestation;
import com.invoance.model.IngestAttestationResponse;
import com.invoance.model.ListAttestationsResponse;
import com.invoance.model.SignatureVerificationResult;
import com.invoance.model.VerifyAttestationResponse;
import com.invoance.param.IngestAttestationParams;
import com.invoance.param.ListAttestationsParams;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** AI Attestations resource — {@code client.attestations()}. */
public final class Attestations {

    private final Http t;

    public Attestations(Http t) {
        this.t = t;
    }

    /** POST /ai/attestations — anchor an AI attestation. */
    public IngestAttestationResponse ingest(IngestAttestationParams params) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", params.type);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("input", params.input);
        payload.put("output", params.output);
        body.put("payload", payload);

        Map<String, Object> context = new LinkedHashMap<>();
        context.put("model_provider", params.modelProvider);
        context.put("model_name", params.modelName);
        context.put("model_version", params.modelVersion);
        body.put("context", context);

        Map<String, Object> subject = new LinkedHashMap<>();
        if (params.userId != null) {
            subject.put("user_id", params.userId);
        }
        if (params.sessionId != null) {
            subject.put("session_id", params.sessionId);
        }
        if (params.subjectExtra != null) {
            subject.putAll(params.subjectExtra);
        }
        if (!subject.isEmpty()) {
            body.put("subject", subject);
        }

        if (params.traceId != null) {
            body.put("trace_id", params.traceId);
        }

        return t.post("/ai/attestations", body, params.idempotencyKey, IngestAttestationResponse.class);
    }

    /** GET /ai/attestations — paginated attestation listing. */
    public ListAttestationsResponse list() {
        return list(ListAttestationsParams.builder().build());
    }

    /** GET /ai/attestations — paginated attestation listing. */
    public ListAttestationsResponse list(ListAttestationsParams params) {
        Map<String, Object> q = new LinkedHashMap<>();
        q.put("page", params.page);
        q.put("limit", params.limit);
        q.put("date_from", params.dateFrom);
        q.put("date_to", params.dateTo);
        q.put("attestation_type", params.attestationType);
        q.put("model_provider", params.modelProvider);
        return t.get("/ai/attestations", q, ListAttestationsResponse.class);
    }

    /** GET /ai/attestations/:id — retrieve a single attestation. */
    public AiAttestation get(String attestationId) {
        return t.get("/ai/attestations/" + attestationId, null, AiAttestation.class);
    }

    /** POST /ai/attestations/:id/verify — hash verification. */
    public VerifyAttestationResponse verify(String attestationId, String contentHash) {
        Validate.assertSha256Hex("contentHash", contentHash);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("content_hash", contentHash);
        return t.post("/ai/attestations/" + attestationId + "/verify", body, null,
                VerifyAttestationResponse.class);
    }

    /** GET /ai/attestations/:id/raw — retrieve the raw canonical JSON payload. */
    public Map<String, Object> getRaw(String attestationId) {
        return t.getRaw("/ai/attestations/" + attestationId + "/raw");
    }

    /**
     * Verify by raw payload — hashes client-side, then calls verify.
     *
     * <p>Accepts the canonical JSON stored in Invoance as a raw JSON string. Key
     * order is preserved from the source (the backend hashes using struct field
     * order, not alphabetical), so passing the exact "Raw immutable record"
     * string is safest.
     */
    public VerifyAttestationResponse verifyPayload(String attestationId, String payload) {
        String canonical = Json.reserializeCompactPreserveOrder(payload);
        String contentHash = Crypto.sha256Hex(canonical.getBytes(StandardCharsets.UTF_8));
        return verify(attestationId, contentHash);
    }

    /**
     * Verify by raw payload from bytes (UTF-8 JSON). See {@link #verifyPayload(String, String)}.
     */
    public VerifyAttestationResponse verifyPayload(String attestationId, byte[] payload) {
        return verifyPayload(attestationId, new String(payload, StandardCharsets.UTF_8));
    }

    /**
     * Verify by raw payload from a {@code Map}. Uses insertion order — do NOT
     * pass a {@code Map} unless its iteration order matches the server's struct
     * field order ({@code type}, {@code payload}, {@code context}, {@code subject}).
     * Prefer the raw-string overload.
     */
    public VerifyAttestationResponse verifyPayload(String attestationId, Map<String, Object> payload) {
        String canonical = Json.writeString(payload);
        String contentHash = Crypto.sha256Hex(canonical.getBytes(StandardCharsets.UTF_8));
        return verify(attestationId, contentHash);
    }

    /**
     * Verify the Ed25519 signature of an attestation — fully client-side.
     *
     * <p>Fetches the attestation, then verifies the signature over
     * {@code signed_payload} using {@code public_key}. No trust in the server is
     * required — verification happens entirely in the SDK.
     */
    public SignatureVerificationResult verifySignature(String attestationId) {
        AiAttestation att = get(attestationId);

        byte[] signedPayloadBytes = Crypto.hexToBytes(att.signedPayload);
        byte[] signatureBytes = Crypto.hexToBytes(att.signature);
        byte[] publicKeyBytes = Crypto.hexToBytes(att.publicKey);

        boolean valid = Crypto.ed25519Verify(signedPayloadBytes, signatureBytes, publicKeyBytes);
        String reason = valid ? null : "Signature does not match signed_payload + public_key";

        Map<String, Object> signedData = null;
        try {
            signedData = Json.readMap(signedPayloadBytes);
        } catch (RuntimeException ignored) {
            // not valid JSON object
        }

        return new SignatureVerificationResult(valid, reason, att, signedData);
    }
}
