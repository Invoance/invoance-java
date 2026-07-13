package com.invoance.resource;

import com.invoance.internal.Crypto;
import com.invoance.internal.Http;
import com.invoance.internal.Json;
import com.invoance.model.AuditEvent;
import com.invoance.model.ListAuditEventsResponse;
import com.invoance.param.CreateAuditExportParams;
import com.invoance.param.CreateAuditOrgParams;
import com.invoance.param.CreateAuditStreamParams;
import com.invoance.param.CreatePortalSessionParams;
import com.invoance.param.IngestAuditEventParams;
import com.invoance.param.ListAuditEventsParams;
import com.invoance.param.ListAuditOrgsParams;
import com.invoance.param.UpdateAuditOrgParams;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Audit Logs resource — {@code client.audit()} with five sub-resources:
 * {@code events()}, {@code orgs()}, {@code streams()}, {@code portalSessions()}, {@code exports()}.
 */
public final class Audit {

    private static final DateTimeFormatter RFC3339_UTC =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

    private final Events events;
    private final Orgs orgs;
    private final Streams streams;
    private final PortalSessions portalSessions;
    private final Exports exports;

    public Audit(Http t) {
        this.events = new Events(t);
        this.orgs = new Orgs(t);
        this.streams = new Streams(t);
        this.portalSessions = new PortalSessions(t);
        this.exports = new Exports(t);
    }

    public Events events() {
        return events;
    }

    public Orgs orgs() {
        return orgs;
    }

    public Streams streams() {
        return streams;
    }

    public PortalSessions portalSessions() {
        return portalSessions;
    }

    public Exports exports() {
        return exports;
    }

    /**
     * Derive a stable Idempotency-Key from an event body (safe-retry helper):
     * {@code "idem_" + sha256hex(stableStringify(body))}.
     */
    public static String contentIdempotencyKey(Map<String, Object> body) {
        String stable = Json.stableStringify(body);
        return "idem_" + Crypto.sha256Hex(stable.getBytes(StandardCharsets.UTF_8));
    }

    // ── sub-resources ─────────────────────────────────────────

    /** {@code client.audit().events()}. */
    public static final class Events {
        private final Http t;

        Events(Http t) {
            this.t = t;
        }

        /** POST /audit/events — append one signed event. */
        public Map<String, Object> ingest(IngestAuditEventParams params) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("organization_id", params.organizationId);
            body.put("action", params.action);
            body.put("occurred_at",
                    params.occurredAt != null ? params.occurredAt : nowRfc3339());
            body.put("actor", params.actor);
            body.put("targets", params.targets != null ? params.targets : new ArrayList<>());
            if (params.context != null) {
                body.put("context", params.context);
            }
            if (params.metadata != null) {
                body.put("metadata", params.metadata);
            }
            // The ledger requires an Idempotency-Key; derive a content-stable one if absent.
            String idem = params.idempotencyKey != null
                    ? params.idempotencyKey
                    : contentIdempotencyKey(body);
            return t.postMap("/audit/events", body, idem);
        }

        /** GET /audit/events — keyset-paginated listing. */
        public ListAuditEventsResponse list() {
            return list(ListAuditEventsParams.builder().build());
        }

        /** GET /audit/events — keyset-paginated listing. */
        public ListAuditEventsResponse list(ListAuditEventsParams params) {
            Map<String, Object> q = new LinkedHashMap<>();
            q.put("organization_id", params.organizationId);
            q.put("actions", params.actions);
            q.put("actor_id", params.actorId);
            q.put("target_id", params.targetId);
            q.put("range_start", params.rangeStart);
            q.put("range_end", params.rangeEnd);
            q.put("limit", params.limit);
            q.put("cursor", params.cursor);
            return t.get("/audit/events", q, ListAuditEventsResponse.class);
        }

        /** GET /audit/events/:id */
        public AuditEvent get(String eventId) {
            return t.get("/audit/events/" + eventId, null, AuditEvent.class);
        }

        /** GET /audit/events/:id/verify — server-side verify (pinned key). */
        public Map<String, Object> verify(String eventId) {
            return t.getMap("/audit/events/" + eventId + "/verify", null);
        }
    }

    /** {@code client.audit().orgs()}. */
    public static final class Orgs {
        private final Http t;

        Orgs(Http t) {
            this.t = t;
        }

        public Map<String, Object> create(CreateAuditOrgParams params) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("organization_id", params.organizationId);
            if (params.name != null) {
                body.put("name", params.name);
            }
            return t.postMap("/audit/orgs", body, null);
        }

        /** GET /audit/orgs — archived orgs are excluded unless {@code includeArchived(true)}. */
        public Map<String, Object> list() {
            return list(ListAuditOrgsParams.builder().build());
        }

        /** GET /audit/orgs — archived orgs are excluded unless {@code includeArchived(true)}. */
        public Map<String, Object> list(ListAuditOrgsParams params) {
            Map<String, Object> q = new LinkedHashMap<>();
            q.put("include_archived", params.includeArchived);
            return t.getMap("/audit/orgs", q);
        }

        /** PATCH /audit/orgs/:id — rename an org ({@code clearName()} sends {@code "name": null}). */
        public Map<String, Object> update(String organizationId, UpdateAuditOrgParams params) {
            Map<String, Object> body = new LinkedHashMap<>();
            if (params.clearName) {
                body.put("name", null);
            } else if (params.name != null) {
                body.put("name", params.name);
            }
            return t.patchMap("/audit/orgs/" + organizationId, body);
        }

        /** POST /audit/orgs/:id/archive — idempotent; freezes new activity, history stays verifiable. */
        public Map<String, Object> archive(String organizationId) {
            return t.postMap("/audit/orgs/" + organizationId + "/archive", null, null);
        }

        /** POST /audit/orgs/:id/unarchive — idempotent. */
        public Map<String, Object> unarchive(String organizationId) {
            return t.postMap("/audit/orgs/" + organizationId + "/unarchive", null, null);
        }

        /** DELETE /audit/orgs/:id — only when nothing signed would be destroyed (409 otherwise). */
        public Map<String, Object> delete(String organizationId) {
            return t.deleteMap("/audit/orgs/" + organizationId);
        }

        public Map<String, Object> integrity(String organizationId) {
            return t.getMap("/audit/orgs/" + organizationId + "/integrity", null);
        }

        public Map<String, Object> setRetention(String organizationId, int days) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("days", days);
            return t.putMap("/audit/orgs/" + organizationId + "/retention", body);
        }
    }

    /** {@code client.audit().streams()}. */
    public static final class Streams {
        private final Http t;

        Streams(Http t) {
            this.t = t;
        }

        /** Create a webhook stream; the signing secret is returned ONCE. */
        public Map<String, Object> create(String organizationId, CreateAuditStreamParams params) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("type", params.type != null ? params.type : "webhook");
            body.put("url", params.url);
            return t.postMap("/audit/orgs/" + organizationId + "/streams", body, null);
        }

        public Map<String, Object> list(String organizationId) {
            return t.getMap("/audit/orgs/" + organizationId + "/streams", null);
        }

        public Map<String, Object> delete(String organizationId, String streamId) {
            return t.deleteMap("/audit/orgs/" + organizationId + "/streams/" + streamId);
        }

        public Map<String, Object> test(String organizationId, String streamId) {
            return t.postMap("/audit/orgs/" + organizationId + "/streams/" + streamId + "/test",
                    null, null);
        }
    }

    /** {@code client.audit().portalSessions()}. */
    public static final class PortalSessions {
        private final Http t;

        PortalSessions(Http t) {
            this.t = t;
        }

        /** Mint a one-time hosted-viewer link. */
        public Map<String, Object> create(CreatePortalSessionParams params) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("organization_id", params.organizationId);
            body.put("intent", params.intent);
            if (params.sessionDurationSeconds != null) {
                body.put("session_duration_seconds", params.sessionDurationSeconds);
            }
            if (params.linkDurationSeconds != null) {
                body.put("link_duration_seconds", params.linkDurationSeconds);
            }
            return t.postMap("/audit/portal_sessions", body, null);
        }
    }

    /** {@code client.audit().exports()}. */
    public static final class Exports {
        private final Http t;

        Exports(Http t) {
            this.t = t;
        }

        /** Queue an async CSV/NDJSON export job. */
        public Map<String, Object> create(CreateAuditExportParams params) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("organization_id", params.organizationId);
            body.put("format", params.format);
            if (params.filters != null) {
                body.put("filters", params.filters);
            }
            return t.postMap("/audit/exports", body, null);
        }

        /** Poll a job; when {@code status == "ready"} the response has {@code download_url}. */
        public Map<String, Object> get(String exportId) {
            return t.getMap("/audit/exports/" + exportId, null);
        }
    }

    private static String nowRfc3339() {
        return RFC3339_UTC.format(Instant.now());
    }
}
