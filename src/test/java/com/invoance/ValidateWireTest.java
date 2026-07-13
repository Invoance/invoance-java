package com.invoance;

import com.invoance.exception.AuthenticationException;
import com.invoance.model.ValidationResult;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Wire-shape assertions for {@code validate()} / {@code me()} (mock HTTP server). */
class ValidateWireTest {

    /** A key holding only audit:* scopes — /v1/me needs no scope, so this still validates. */
    private static final String ME_JSON =
            "{\"valid\":true,"
                    + "\"organization\":{\"id\":\"org_1\",\"name\":\"Acme\",\"issuer_name\":\"Acme Corp\","
                    + "\"primary_domain\":\"acme.example\",\"domain_verified\":true,\"plan_tier\":\"growth\"},"
                    + "\"tenant\":{\"id\":\"ten_1\",\"name\":\"Acme Prod\"},"
                    + "\"api_key\":{\"id\":\"key_1\",\"name\":\"ci\",\"key_prefix\":\"inv_test\","
                    + "\"key_last4\":\"ab12\",\"scopes\":[\"audit:read\",\"audit:write\"],"
                    + "\"created_at\":\"2026-07-01T00:00:00.000Z\",\"last_used_at\":null},"
                    + "\"limits\":{\"rate_limit_per_sec\":50}}";

    private HttpServer server;
    private InvoanceClient client;

    private volatile String lastMethod;
    private volatile String lastPath;
    private volatile int nextStatus = 200;
    private volatile String nextResponse = ME_JSON;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            lastMethod = exchange.getRequestMethod();
            URI uri = exchange.getRequestURI();
            lastPath = uri.getRawQuery() == null
                    ? uri.getRawPath()
                    : uri.getRawPath() + "?" + uri.getRawQuery();
            exchange.getRequestBody().readAllBytes();
            byte[] resp = nextResponse.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(nextStatus, resp.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(resp);
            }
        });
        server.start();
        client = new InvoanceClient(ClientConfig.builder()
                .apiKey("inv_test_key")
                .baseUrl("http://127.0.0.1:" + server.getAddress().getPort())
                .build());
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    void validateProbesGetMe() {
        ValidationResult result = client.validate();
        assertEquals("GET", lastMethod);
        assertEquals("/v1/me", lastPath);
        assertTrue(result.isValid());
        assertNull(result.getReason());
    }

    @Test
    void validateSucceedsForScopeLimitedKey() {
        // ME_JSON's api_key carries only audit:* scopes; /v1/me requires none,
        // so the old GET /v1/events 403-on-scope misreport can't happen.
        ValidationResult result = client.validate();
        assertTrue(result.isValid());
        assertNull(result.getReason());
    }

    @Test
    void validate401IsInvalidKey() {
        nextStatus = 401;
        nextResponse = "{\"error\":\"invalid_api_key\"}";
        ValidationResult result = client.validate();
        assertEquals("/v1/me", lastPath);
        assertFalse(result.isValid());
        assertEquals("Authentication failed — check INVOANCE_API_KEY", result.getReason());
    }

    @Test
    void validate403IsAuthenticatedButIpBlocked() {
        nextStatus = 403;
        nextResponse = "{\"error\":\"ip_blocked\"}";
        ValidationResult result = client.validate();
        assertTrue(result.isValid());
        assertNotNull(result.getReason());
        assertTrue(result.getReason().contains("IP"));
    }

    @Test
    void validate429IsAuthenticatedButRateLimited() {
        nextStatus = 429;
        nextResponse = "{\"error\":\"rate_limited\"}";
        ValidationResult result = client.validate();
        assertTrue(result.isValid());
        assertTrue(result.getReason().contains("rate limited"));
    }

    @Test
    void validateNeverThrowsOnUnreachableServer() throws IOException {
        server.stop(0);
        ValidationResult result = client.validate();
        assertFalse(result.isValid());
        assertTrue(result.getReason().startsWith("Server unreachable:"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void meReturnsRawDecodedBody() {
        Map<String, Object> me = client.me();
        assertEquals("GET", lastMethod);
        assertEquals("/v1/me", lastPath);
        assertEquals(Boolean.TRUE, me.get("valid"));

        Map<String, Object> org = (Map<String, Object>) me.get("organization");
        assertEquals("org_1", org.get("id"));
        assertEquals("growth", org.get("plan_tier"));

        Map<String, Object> apiKey = (Map<String, Object>) me.get("api_key");
        assertEquals("inv_test", apiKey.get("key_prefix"));
        assertEquals(List.of("audit:read", "audit:write"), apiKey.get("scopes"));

        Map<String, Object> limits = (Map<String, Object>) me.get("limits");
        assertEquals(50, limits.get("rate_limit_per_sec"));
    }

    @Test
    void meThrowsMappedExceptionOn401() {
        nextStatus = 401;
        nextResponse = "{\"error\":\"invalid_api_key\"}";
        AuthenticationException e = assertThrows(AuthenticationException.class, () -> client.me());
        assertEquals("invalid_api_key", e.getErrorCode());
        assertEquals(401, e.getStatusCode());
    }
}
