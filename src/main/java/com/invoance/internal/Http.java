package com.invoance.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.invoance.Version;
import com.invoance.exception.NetworkException;
import com.invoance.exception.RequestContext;
import com.invoance.exception.TimeoutException;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Low-level HTTP transport built on the JDK {@link HttpClient}.
 *
 * <p>Transport-level failures (DNS/connection/TLS) become {@link NetworkException};
 * timeouts become {@link TimeoutException}; non-2xx responses become the mapped
 * {@link com.invoance.exception.InvoanceException} subclass.
 *
 * @internal
 */
public final class Http {

    private final ResolvedConfig cfg;
    private final HttpClient client;
    private final Map<String, String> baseHeaders;

    public Http(ResolvedConfig cfg) {
        this.cfg = cfg;
        this.client = HttpClient.newBuilder()
                .connectTimeout(cfg.timeout)
                .build();

        Map<String, String> h = new LinkedHashMap<>();
        h.put("Authorization", "Bearer " + cfg.apiKey);
        h.put("Accept", "application/json");
        h.put("Content-Type", "application/json");
        h.put("User-Agent", "invoance-java/" + Version.SDK_VERSION);
        if (cfg.extraHeaders != null) {
            h.putAll(cfg.extraHeaders);
        }
        this.baseHeaders = h;
    }

    // ── typed JSON entrypoints ────────────────────────────────

    public <T> T get(String path, Map<String, Object> params, Class<T> type) {
        Map<String, Object> body = getMap(path, params);
        return Json.convert(body, type);
    }

    public <T> T get(String path, Map<String, Object> params, TypeReference<T> type) {
        Map<String, Object> body = getMap(path, params);
        return Json.MAPPER.convertValue(body, type);
    }

    public <T> T post(String path, Map<String, Object> body, String idempotencyKey, Class<T> type) {
        Map<String, Object> resp = postMap(path, body, idempotencyKey);
        return Json.convert(resp, type);
    }

    public <T> T put(String path, Map<String, Object> body, Class<T> type) {
        Map<String, Object> resp = putMap(path, body);
        return Json.convert(resp, type);
    }

    public <T> T patch(String path, Map<String, Object> body, Class<T> type) {
        Map<String, Object> resp = patchMap(path, body);
        return Json.convert(resp, type);
    }

    public <T> T delete(String path, Class<T> type) {
        Map<String, Object> resp = deleteMap(path);
        return Json.convert(resp, type);
    }

    // ── raw-map entrypoints (audit "raw object" returns) ──────

    public Map<String, Object> getMap(String path, Map<String, Object> params) {
        RequestContext rc = new RequestContext("GET", path);
        HttpRequest req = baseRequest(buildUri(path, params), rc).GET().build();
        return handle(send(req, rc), rc);
    }

    public Map<String, Object> postMap(String path, Map<String, Object> body, String idempotencyKey) {
        RequestContext rc = new RequestContext("POST", path);
        HttpRequest.Builder b = baseRequest(buildUri(path, null), rc);
        String idem = idempotencyKey != null ? idempotencyKey : cfg.idempotencyKey;
        if (idem != null) {
            b.header("Idempotency-Key", idem);
        }
        b.POST(bodyPublisher(body));
        return handle(send(b.build(), rc), rc);
    }

    public Map<String, Object> putMap(String path, Map<String, Object> body) {
        RequestContext rc = new RequestContext("PUT", path);
        HttpRequest req = baseRequest(buildUri(path, null), rc)
                .PUT(bodyPublisher(body))
                .build();
        return handle(send(req, rc), rc);
    }

    public Map<String, Object> patchMap(String path, Map<String, Object> body) {
        RequestContext rc = new RequestContext("PATCH", path);
        HttpRequest req = baseRequest(buildUri(path, null), rc)
                .method("PATCH", bodyPublisher(body))
                .build();
        return handle(send(req, rc), rc);
    }

    public Map<String, Object> deleteMap(String path) {
        RequestContext rc = new RequestContext("DELETE", path);
        HttpRequest req = baseRequest(buildUri(path, null), rc).DELETE().build();
        return handle(send(req, rc), rc);
    }

    /** GET returning the raw decoded JSON as a {@code Map} (untyped). */
    public Map<String, Object> getRaw(String path) {
        return getMap(path, null);
    }

    /** GET returning raw bytes; sets {@code Accept: application/octet-stream}, drops Content-Type. */
    public byte[] getBytes(String path) {
        RequestContext rc = new RequestContext("GET", path);
        HttpRequest.Builder b = HttpRequest.newBuilder(buildUri(path, null))
                .timeout(cfg.timeout);
        for (Map.Entry<String, String> e : baseHeaders.entrySet()) {
            if (e.getKey().equalsIgnoreCase("Content-Type")) {
                continue;
            }
            if (e.getKey().equalsIgnoreCase("Accept")) {
                continue;
            }
            b.header(e.getKey(), e.getValue());
        }
        b.header("Accept", "application/octet-stream");
        b.GET();

        HttpResponse<byte[]> resp = sendBytes(b.build(), rc);
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            Map<String, Object> body = null;
            try {
                body = Json.readMap(resp.body());
            } catch (RuntimeException ignored) {
                // non-JSON error body
            }
            Errors.throwForStatus(resp.statusCode(), body, rc, retryAfter(resp));
        }
        return resp.body();
    }

    // ── internals ─────────────────────────────────────────────

    private HttpRequest.Builder baseRequest(URI uri, RequestContext rc) {
        HttpRequest.Builder b = HttpRequest.newBuilder(uri).timeout(cfg.timeout);
        for (Map.Entry<String, String> e : baseHeaders.entrySet()) {
            b.header(e.getKey(), e.getValue());
        }
        return b;
    }

    private HttpRequest.BodyPublisher bodyPublisher(Map<String, Object> body) {
        if (body == null) {
            return HttpRequest.BodyPublishers.noBody();
        }
        return HttpRequest.BodyPublishers.ofByteArray(Json.writeBytes(body));
    }

    private URI buildUri(String path, Map<String, Object> params) {
        StringBuilder sb = new StringBuilder();
        sb.append(cfg.baseUrl).append('/').append(cfg.apiVersion).append(path);
        if (params != null) {
            StringBuilder qs = new StringBuilder();
            for (Map.Entry<String, Object> e : params.entrySet()) {
                if (e.getValue() == null) {
                    continue;
                }
                if (qs.length() > 0) {
                    qs.append('&');
                }
                qs.append(URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8))
                        .append('=')
                        .append(URLEncoder.encode(String.valueOf(e.getValue()), StandardCharsets.UTF_8));
            }
            if (qs.length() > 0) {
                sb.append('?').append(qs);
            }
        }
        return URI.create(sb.toString());
    }

    private HttpResponse<byte[]> send(HttpRequest req, RequestContext rc) {
        return sendBytes(req, rc);
    }

    private HttpResponse<byte[]> sendBytes(HttpRequest req, RequestContext rc) {
        try {
            return client.send(req, HttpResponse.BodyHandlers.ofByteArray());
        } catch (HttpTimeoutException e) {
            throw new TimeoutException(
                    "Request timed out after " + cfg.timeout.toMillis() + "ms on "
                            + rc.getMethod() + " " + rc.getPath(),
                    e);
        } catch (IOException e) {
            throw new NetworkException(
                    "Network failure on " + rc.getMethod() + " " + rc.getPath() + ": " + e.getMessage(),
                    e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NetworkException(
                    "Request interrupted on " + rc.getMethod() + " " + rc.getPath(), e);
        }
    }

    private Map<String, Object> handle(HttpResponse<byte[]> resp, RequestContext rc) {
        Map<String, Object> body = null;
        byte[] raw = resp.body();
        if (raw != null && raw.length > 0) {
            try {
                body = Json.readMap(raw);
            } catch (RuntimeException ignored) {
                // empty or non-JSON body
            }
        }
        Errors.throwForStatus(resp.statusCode(), body, rc, retryAfter(resp));
        return body;
    }

    private static Double retryAfter(HttpResponse<?> resp) {
        return resp.headers().firstValue("retry-after")
                .map(Http::parseRetryAfter)
                .orElse(null);
    }

    static Double parseRetryAfter(String value) {
        if (value == null) {
            return null;
        }
        try {
            double seconds = Double.parseDouble(value.trim());
            if (!Double.isNaN(seconds) && !Double.isInfinite(seconds) && seconds >= 0) {
                return seconds;
            }
        } catch (NumberFormatException ignored) {
            // fall through to HTTP-date parsing
        }
        try {
            ZonedDateTime when = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME);
            long deltaMillis = when.toInstant().toEpochMilli() - System.currentTimeMillis();
            double delta = deltaMillis / 1000.0;
            return Math.max(0.0, delta);
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
