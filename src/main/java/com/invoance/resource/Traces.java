package com.invoance.resource;

import com.invoance.internal.Http;
import com.invoance.model.CreateTraceResponse;
import com.invoance.model.DeleteTraceResponse;
import com.invoance.model.ListTracesResponse;
import com.invoance.model.SealTraceResponse;
import com.invoance.model.TraceDetail;
import com.invoance.model.TraceProofBundle;
import com.invoance.param.CreateTraceParams;
import com.invoance.param.GetTraceParams;
import com.invoance.param.ListTracesParams;

import java.util.LinkedHashMap;
import java.util.Map;

/** Traces resource — {@code client.traces()}. */
public final class Traces {

    private final Http t;

    public Traces(Http t) {
        this.t = t;
    }

    /** POST /traces — create a new trace. */
    public CreateTraceResponse create(CreateTraceParams params) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("label", params.label);
        if (params.metadata != null) {
            body.put("metadata", params.metadata);
        }
        return t.post("/traces", body, null, CreateTraceResponse.class);
    }

    /** GET /traces — paginated trace listing. */
    public ListTracesResponse list() {
        return list(ListTracesParams.builder().build());
    }

    /** GET /traces — paginated trace listing. */
    public ListTracesResponse list(ListTracesParams params) {
        Map<String, Object> q = new LinkedHashMap<>();
        q.put("page", params.page);
        q.put("limit", params.limit);
        q.put("status", params.status);
        return t.get("/traces", q, ListTracesResponse.class);
    }

    /** GET /traces/:traceId — get trace detail with paginated events. */
    public TraceDetail get(String traceId) {
        return get(traceId, GetTraceParams.builder().build());
    }

    /** GET /traces/:traceId — get trace detail with paginated events. */
    public TraceDetail get(String traceId, GetTraceParams params) {
        Map<String, Object> q = new LinkedHashMap<>();
        q.put("event_page", params.eventPage);
        q.put("event_limit", params.eventLimit);
        return t.get("/traces/" + traceId, q, TraceDetail.class);
    }

    /** DELETE /traces/:traceId — delete an empty open trace. */
    public DeleteTraceResponse delete(String traceId) {
        return t.delete("/traces/" + traceId, DeleteTraceResponse.class);
    }

    /** POST /traces/:traceId/seal — seal a trace (async, returns 202). */
    public SealTraceResponse seal(String traceId) {
        return t.post("/traces/" + traceId + "/seal", new LinkedHashMap<>(), null,
                SealTraceResponse.class);
    }

    /** GET /traces/:traceId/proof — export proof bundle as JSON (sealed traces only). */
    public TraceProofBundle proof(String traceId) {
        return t.get("/traces/" + traceId + "/proof", null, TraceProofBundle.class);
    }

    /** GET /traces/:traceId/proof/pdf — download proof bundle as PDF (sealed traces only). */
    public byte[] proofPdf(String traceId) {
        return t.getBytes("/traces/" + traceId + "/proof/pdf");
    }
}
