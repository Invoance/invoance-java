package com.invoance.internal;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Shared, pre-configured Jackson {@link ObjectMapper}s plus the deterministic
 * serializers the crypto helpers depend on.
 *
 * <p>Byte-parity with JS {@code JSON.stringify} matters here: the output must not
 * escape forward slashes and must emit non-ASCII characters literally as UTF-8.
 * Jackson does not escape forward slashes by default, and we disable its
 * non-ASCII escaping explicitly so, e.g., {@code "é"} is emitted as the raw
 * two-byte UTF-8 sequence rather than {@code é}.
 *
 * @internal
 */
public final class Json {

    /**
     * Compact mapper for typed request/response (de)serialization. Preserves
     * insertion order of {@code Map} values and does not escape non-ASCII.
     */
    public static final ObjectMapper MAPPER = build();

    private static ObjectMapper build() {
        JsonMapper m = JsonMapper.builder().build();
        // Emit non-ASCII literally (match JS JSON.stringify). Forward slashes are
        // already left unescaped by Jackson's default; we make sure of it.
        m.getFactory().setCharacterEscapes(null);
        return m;
    }

    private Json() {}

    public static String writeString(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("failed to serialize JSON: " + e.getMessage(), e);
        }
    }

    public static byte[] writeBytes(Object value) {
        try {
            return MAPPER.writeValueAsBytes(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("failed to serialize JSON: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> readMap(String json) {
        try {
            return MAPPER.readValue(json, new TypeReference<LinkedHashMap<String, Object>>() {});
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("failed to parse JSON object: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> readMap(byte[] json) {
        try {
            return MAPPER.readValue(json, new TypeReference<LinkedHashMap<String, Object>>() {});
        } catch (Exception e) {
            throw new IllegalArgumentException("failed to parse JSON object: " + e.getMessage(), e);
        }
    }

    public static <T> T convert(Object value, Class<T> type) {
        return MAPPER.convertValue(value, type);
    }

    public static <T> T readValue(byte[] json, Class<T> type) {
        try {
            return MAPPER.readValue(json, type);
        } catch (Exception e) {
            throw new IllegalArgumentException("failed to parse JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Parse a JSON string into a {@link JsonNode}, preserving object key order
     * (Jackson backs object nodes with {@code LinkedHashMap}). Then re-serialize
     * compact — equivalent to JS {@code JSON.stringify(JSON.parse(s))}.
     */
    public static String reserializeCompactPreserveOrder(String json) {
        try {
            JsonNode node = MAPPER.readTree(json);
            return MAPPER.writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("invalid JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Compact JSON with ALL object keys sorted deeply (alphabetical). No null
     * stripping. Mirrors the reference SDK's {@code stableStringify}.
     */
    public static String stableStringify(Object value) {
        try {
            return MAPPER.writeValueAsString(sortDeep(value));
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("failed to serialize JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Deep-sort every object's keys alphabetically. Arrays keep order; scalars
     * pass through. Operates on the plain Java object graph
     * ({@code Map}/{@code List}/scalar).
     */
    @SuppressWarnings("unchecked")
    public static Object sortDeep(Object v) {
        if (v instanceof Map) {
            Map<String, Object> src = (Map<String, Object>) v;
            TreeMap<String, Object> out = new TreeMap<>();
            for (Map.Entry<String, Object> e : src.entrySet()) {
                out.put(e.getKey(), sortDeep(e.getValue()));
            }
            return out;
        }
        if (v instanceof List) {
            List<Object> src = (List<Object>) v;
            List<Object> out = new ArrayList<>(src.size());
            for (Object item : src) {
                out.add(sortDeep(item));
            }
            return out;
        }
        return v;
    }

    /**
     * Deeply remove null-valued members from objects, recursing into arrays.
     * Mirrors the reference SDK's {@code stripNulls}.
     */
    @SuppressWarnings("unchecked")
    public static Object stripNulls(Object v) {
        if (v instanceof Map) {
            Map<String, Object> src = (Map<String, Object>) v;
            LinkedHashMap<String, Object> out = new LinkedHashMap<>();
            for (Map.Entry<String, Object> e : src.entrySet()) {
                if (e.getValue() == null) {
                    continue;
                }
                out.put(e.getKey(), stripNulls(e.getValue()));
            }
            return out;
        }
        if (v instanceof List) {
            List<Object> src = (List<Object>) v;
            List<Object> out = new ArrayList<>(src.size());
            for (Object item : src) {
                out.add(stripNulls(item));
            }
            return out;
        }
        return v;
    }
}
