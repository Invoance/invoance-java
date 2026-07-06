package com.invoance.resource;

import com.invoance.exception.InvoanceException;
import com.invoance.internal.Crypto;
import com.invoance.internal.Http;
import com.invoance.internal.Validate;
import com.invoance.model.AnchorDocumentResponse;
import com.invoance.model.DocumentEvent;
import com.invoance.model.ListDocumentsResponse;
import com.invoance.model.VerifyDocumentResponse;
import com.invoance.param.AnchorDocumentParams;
import com.invoance.param.AnchorFileParams;
import com.invoance.param.ListDocumentsParams;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/** Documents resource — {@code client.documents()}. */
public final class Documents {

    private final Http t;

    public Documents(Http t) {
        this.t = t;
    }

    /** POST /document/anchor — anchor a document hash. */
    public AnchorDocumentResponse anchor(AnchorDocumentParams params) {
        Validate.assertSha256Hex("documentHash", params.documentHash);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("document_hash", params.documentHash);
        if (params.documentRef != null) {
            body.put("document_ref", params.documentRef);
        }
        if (params.eventType != null) {
            body.put("event_type", params.eventType);
        }
        if (params.originalBytesB64 != null) {
            body.put("original_bytes_b64", params.originalBytesB64);
        }
        if (params.metadata != null) {
            body.put("metadata", params.metadata);
        }
        if (params.traceId != null) {
            body.put("trace_id", params.traceId);
        }
        return t.post("/document/anchor", body, params.idempotencyKey, AnchorDocumentResponse.class);
    }

    /**
     * Convenience helper — reads a file (path or bytes), computes the SHA-256
     * hash, base64-encodes the bytes, and calls {@link #anchor}.
     */
    public AnchorDocumentResponse anchorFile(AnchorFileParams params) {
        byte[] content;
        String defaultRef = null;
        if (params.file != null) {
            try {
                content = Files.readAllBytes(params.file);
            } catch (IOException e) {
                throw new InvoanceException(
                        "failed to read file: " + params.file + " (" + e.getMessage() + ")", e);
            }
            defaultRef = params.file.getFileName().toString();
        } else if (params.bytes != null) {
            content = params.bytes;
        } else {
            throw new InvoanceException("anchorFile requires either `file` or `bytes`");
        }

        String documentHash = Crypto.sha256Hex(content);
        String documentRef = params.documentRef != null ? params.documentRef : defaultRef;
        String originalBytesB64 = params.skipOriginal
                ? null
                : Base64.getEncoder().encodeToString(content);

        return anchor(AnchorDocumentParams.builder()
                .documentHash(documentHash)
                .documentRef(documentRef)
                .eventType(params.eventType)
                .metadata(params.metadata)
                .idempotencyKey(params.idempotencyKey)
                .originalBytesB64(originalBytesB64)
                .traceId(params.traceId)
                .build());
    }

    /** GET /document — paginated document listing. */
    public ListDocumentsResponse list() {
        return list(ListDocumentsParams.builder().build());
    }

    /** GET /document — paginated document listing. */
    public ListDocumentsResponse list(ListDocumentsParams params) {
        Map<String, Object> q = new LinkedHashMap<>();
        q.put("page", params.page);
        q.put("limit", params.limit);
        q.put("date_from", params.dateFrom);
        q.put("date_to", params.dateTo);
        q.put("document_ref", params.documentRef);
        return t.get("/document", q, ListDocumentsResponse.class);
    }

    /** GET /document/:eventId — retrieve a single document. */
    public DocumentEvent get(String eventId) {
        return t.get("/document/" + eventId, null, DocumentEvent.class);
    }

    /** GET /document/:eventId/original — download the original document as raw bytes. */
    public byte[] getOriginal(String eventId) {
        return t.getBytes("/document/" + eventId + "/original");
    }

    /** POST /document/:eventId/verify — hash verification. */
    public VerifyDocumentResponse verify(String eventId, String documentHash) {
        Validate.assertSha256Hex("documentHash", documentHash);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("document_hash", documentHash);
        return t.post("/document/" + eventId + "/verify", body, null, VerifyDocumentResponse.class);
    }
}
