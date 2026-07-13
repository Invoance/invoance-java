package com.invoance;

import com.invoance.exception.ConflictException;
import com.invoance.param.ListAuditOrgsParams;
import com.invoance.param.UpdateAuditOrgParams;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Wire-shape assertions for the audit orgs lifecycle methods (mock HTTP server). */
class AuditOrgsWireTest {

    private static final String ORG_JSON =
            "{\"id\":\"aorg_1\",\"organization_id\":\"org_ext_1\",\"external_id\":null,"
                    + "\"name\":\"Acme\",\"retention_days\":365,"
                    + "\"created_at\":\"2026-07-01T00:00:00.000Z\",\"archived_at\":null}";

    private HttpServer server;
    private InvoanceClient client;

    private volatile String lastMethod;
    private volatile String lastPath;
    private volatile String lastBody;
    private volatile int nextStatus = 200;
    private volatile String nextResponse = ORG_JSON;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            lastMethod = exchange.getRequestMethod();
            URI uri = exchange.getRequestURI();
            lastPath = uri.getRawQuery() == null
                    ? uri.getRawPath()
                    : uri.getRawPath() + "?" + uri.getRawQuery();
            lastBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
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
    void updateSendsPatchWithName() {
        Map<String, Object> resp = client.audit().orgs().update("aorg_1",
                UpdateAuditOrgParams.builder().name("New Name").build());
        assertEquals("PATCH", lastMethod);
        assertEquals("/v1/audit/orgs/aorg_1", lastPath);
        assertEquals("{\"name\":\"New Name\"}", lastBody);
        assertEquals("aorg_1", resp.get("id"));
    }

    @Test
    void updateClearNameSendsJsonNull() {
        client.audit().orgs().update("aorg_1",
                UpdateAuditOrgParams.builder().clearName().build());
        assertEquals("PATCH", lastMethod);
        assertEquals("/v1/audit/orgs/aorg_1", lastPath);
        assertEquals("{\"name\":null}", lastBody);
    }

    @Test
    void updateParamsRequireNameOrClearName() {
        assertThrows(IllegalStateException.class,
                () -> UpdateAuditOrgParams.builder().build());
    }

    @Test
    void updateParamsLastWriteWins() {
        // clearName() then name(...) must rename, not silently clear.
        client.audit().orgs().update("aorg_1",
                UpdateAuditOrgParams.builder().clearName().name("Kept").build());
        assertEquals("{\"name\":\"Kept\"}", lastBody);
    }

    @Test
    void archivePostsToArchivePath() {
        nextResponse = ORG_JSON.replace(
                "\"archived_at\":null", "\"archived_at\":\"2026-07-13T00:00:00.000Z\"");
        Map<String, Object> resp = client.audit().orgs().archive("aorg_1");
        assertEquals("POST", lastMethod);
        assertEquals("/v1/audit/orgs/aorg_1/archive", lastPath);
        assertTrue(lastBody.isEmpty());
        assertEquals("2026-07-13T00:00:00.000Z", resp.get("archived_at"));
    }

    @Test
    void unarchivePostsToUnarchivePath() {
        Map<String, Object> resp = client.audit().orgs().unarchive("aorg_1");
        assertEquals("POST", lastMethod);
        assertEquals("/v1/audit/orgs/aorg_1/unarchive", lastPath);
        assertTrue(lastBody.isEmpty());
        assertNull(resp.get("archived_at"));
    }

    @Test
    void deleteSendsDeleteVerb() {
        nextResponse = "{\"deleted\":true,\"id\":\"aorg_1\"}";
        Map<String, Object> resp = client.audit().orgs().delete("aorg_1");
        assertEquals("DELETE", lastMethod);
        assertEquals("/v1/audit/orgs/aorg_1", lastPath);
        assertEquals(Boolean.TRUE, resp.get("deleted"));
        assertEquals("aorg_1", resp.get("id"));
    }

    @Test
    void deleteConflictMapsToConflictException() {
        nextStatus = 409;
        nextResponse = "{\"error\":\"org_not_deletable\"}";
        ConflictException e = assertThrows(ConflictException.class,
                () -> client.audit().orgs().delete("aorg_1"));
        assertEquals("org_not_deletable", e.getErrorCode());
        assertEquals(409, e.getStatusCode());
    }

    @Test
    void listExcludesArchivedByDefault() {
        nextResponse = "{\"orgs\":[]}";
        client.audit().orgs().list();
        assertEquals("GET", lastMethod);
        assertEquals("/v1/audit/orgs", lastPath);
    }

    @Test
    void listIncludeArchivedAddsQueryParam() {
        nextResponse = "{\"orgs\":[]}";
        client.audit().orgs().list(
                ListAuditOrgsParams.builder().includeArchived(true).build());
        assertEquals("GET", lastMethod);
        assertEquals("/v1/audit/orgs?include_archived=true", lastPath);
    }
}
