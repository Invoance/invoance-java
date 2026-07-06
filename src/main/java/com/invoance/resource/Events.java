package com.invoance.resource;

import com.invoance.exception.ValidationException;
import com.invoance.internal.Http;
import com.invoance.internal.Validate;
import com.invoance.model.ComplianceEvent;
import com.invoance.model.IngestEventResponse;
import com.invoance.model.ListEventsResponse;
import com.invoance.model.VerifyEventResponse;
import com.invoance.param.IngestEventParams;
import com.invoance.param.ListEventsParams;
import com.invoance.param.VerifyEventParams;

import java.util.LinkedHashMap;
import java.util.Map;

/** Events resource — {@code client.events()}. */
public final class Events {

    private final Http t;

    public Events(Http t) {
        this.t = t;
    }

    /** POST /events — ingest a compliance event. */
    public IngestEventResponse ingest(IngestEventParams params) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("event_type", params.eventType);
        body.put("payload", params.payload);
        if (params.eventTime != null) {
            body.put("event_time", params.eventTime);
        }
        if (params.traceId != null) {
            body.put("trace_id", params.traceId);
        }
        return t.post("/events", body, params.idempotencyKey, IngestEventResponse.class);
    }

    /** GET /events — paginated event listing. */
    public ListEventsResponse list() {
        return list(ListEventsParams.builder().build());
    }

    /** GET /events — paginated event listing. */
    public ListEventsResponse list(ListEventsParams params) {
        Map<String, Object> q = new LinkedHashMap<>();
        q.put("page", params.page);
        q.put("limit", params.limit);
        q.put("date_from", params.dateFrom);
        q.put("date_to", params.dateTo);
        q.put("event_type", params.eventType);
        return t.get("/events", q, ListEventsResponse.class);
    }

    /** GET /events/:eventId — retrieve a single event. */
    public ComplianceEvent get(String eventId) {
        return t.get("/events/" + eventId, null, ComplianceEvent.class);
    }

    /**
     * POST /events/:eventId/verify — hash verification. Provide either
     * {@code payloadHash} (hex SHA-256) or {@code payload} (raw JSON).
     * Neither throws {@link ValidationException}.
     */
    public VerifyEventResponse verify(String eventId, VerifyEventParams params) {
        if (params.payloadHash == null && params.payload == null) {
            throw new ValidationException(
                    "events.verify requires either `payloadHash` or `payload`");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        if (params.payloadHash != null) {
            Validate.assertSha256Hex("payloadHash", params.payloadHash);
            body.put("payload_hash", params.payloadHash);
        }
        if (params.payload != null) {
            body.put("payload", params.payload);
        }
        return t.post("/events/" + eventId + "/verify", body, null, VerifyEventResponse.class);
    }
}
