package com.invoance.internal;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * {@code invoance.audit/1} canonical serializer (client-side).
 *
 * <p>Reproduces the server's frozen canonicalization so an event's signature can
 * be checked offline. Canonical bytes = build the signed object (signed fields
 * present + non-null, timestamps normalized, forced {@code schema_id}), strip
 * null members recursively, sort every object's keys, emit compact UTF-8.
 *
 * @internal
 */
public final class AuditCanonical {

    public static final String AUDIT_SCHEMA_ID = "invoance.audit/1";

    static final String[] SIGNED_FIELDS = {
            "org_id", "event_id", "seq", "ingested_at", "action",
            "occurred_at", "actor", "targets", "context", "metadata",
    };

    static final String[] REQUIRED_FIELDS = {
            "org_id", "event_id", "seq", "ingested_at", "action",
            "occurred_at", "actor", "targets",
    };

    private static final Pattern RFC3339 = Pattern.compile(
            "^(\\d{4})-(\\d{2})-(\\d{2})[Tt](\\d{2}):(\\d{2}):(\\d{2})(?:\\.(\\d+))?(Z|z|[+-]\\d{2}:\\d{2})$");

    private AuditCanonical() {}

    /** RFC3339 -&gt; the one canonical form: UTC, exactly 3 fractional digits, {@code Z}. */
    public static String normalizeTs(String value) {
        if (value == null) {
            throw new IllegalArgumentException("timestamp must be a string");
        }
        Matcher m = RFC3339.matcher(value.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("invalid RFC3339 timestamp: " + value);
        }
        int yr = Integer.parseInt(m.group(1));
        int mo = Integer.parseInt(m.group(2));
        int dy = Integer.parseInt(m.group(3));
        int hh = Integer.parseInt(m.group(4));
        int mi = Integer.parseInt(m.group(5));
        int ss = Integer.parseInt(m.group(6));
        String frac = m.group(7);
        String off = m.group(8);

        // Truncate fractional to exactly 3 digits (millis), never round.
        String fracPadded = ((frac == null ? "" : frac) + "000").substring(0, 3);
        int millis = Integer.parseInt(fracPadded);

        ZonedDateTime dt = ZonedDateTime.of(
                yr, mo, dy, hh, mi, ss, millis * 1_000_000, ZoneOffset.UTC);

        if (!"Z".equals(off) && !"z".equals(off)) {
            int sign = off.charAt(0) == '+' ? 1 : -1;
            int oh = Integer.parseInt(off.substring(1, 3));
            int om = Integer.parseInt(off.substring(4, 6));
            long offsetSeconds = (long) sign * (oh * 3600L + om * 60L);
            dt = dt.minusSeconds(offsetSeconds);
        }

        return String.format(
                "%04d-%02d-%02dT%02d:%02d:%02d.%03dZ",
                dt.getYear(), dt.getMonthValue(), dt.getDayOfMonth(),
                dt.getHour(), dt.getMinute(), dt.getSecond(),
                dt.getNano() / 1_000_000);
    }

    /** Build the signed object: required-field check, copy signed fields, normalize timestamps, force schema_id. */
    static Map<String, Object> buildSignedObject(Map<String, Object> event) {
        if (event == null) {
            throw new IllegalArgumentException("event must be a JSON object");
        }
        for (String f : REQUIRED_FIELDS) {
            if (event.get(f) == null) {
                throw new IllegalArgumentException("missing required field: " + f);
            }
        }
        LinkedHashMap<String, Object> out = new LinkedHashMap<>();
        for (String f : SIGNED_FIELDS) {
            Object v = event.get(f);
            if (v == null) {
                continue;
            }
            if ("occurred_at".equals(f) || "ingested_at".equals(f)) {
                out.put(f, normalizeTs((String) v));
            } else {
                out.put(f, v);
            }
        }
        out.put("schema_id", AUDIT_SCHEMA_ID);
        return out;
    }

    /** The canonical signed bytes for an audit event. */
    public static byte[] canonicalAuditBytes(Map<String, Object> event) {
        Object signed = Json.sortDeep(Json.stripNulls(buildSignedObject(event)));
        return Json.writeBytes(signed);
    }

    /** {@code payload_hash = SHA-256(canonical bytes)}, lowercase hex. */
    public static String payloadHashHex(byte[] canonical) {
        return Crypto.sha256Hex(canonical);
    }
}
