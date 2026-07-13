# Invoance Java SDK

Official Java SDK for the [Invoance](https://invoance.com) compliance API — cryptographic proof, document anchoring, and AI attestation.

Requires **Java 17+**. Synchronous: methods return typed objects and throw exceptions.

## Install

Gradle:

```groovy
dependencies {
    implementation 'com.invoance:invoance:0.1.0'
}
```

Maven:

```xml
<dependency>
  <groupId>com.invoance</groupId>
  <artifactId>invoance</artifactId>
  <version>0.1.0</version>
</dependency>
```

The only runtime dependency is Jackson (`jackson-databind`).

## Quick start

Set your API key:

```bash
export INVOANCE_API_KEY=invoance_live_...
```

```java
import com.invoance.InvoanceClient;
import com.invoance.param.*;
import com.invoance.model.*;
import java.util.Map;

// Reads INVOANCE_API_KEY and INVOANCE_BASE_URL from the environment
InvoanceClient client = new InvoanceClient();

// Or configure explicitly
InvoanceClient client = InvoanceClient.builder()
        .apiKey("invoance_live_...")
        .build();

// Ingest a compliance event
IngestEventResponse event = client.events().ingest(
        IngestEventParams.builder()
                .eventType("policy.approval")
                .payload(Map.of("policy_id", "pol_001", "decision", "approved"))
                .build());
System.out.println(event.eventId);

// Anchor a document by hash
AnchorDocumentResponse doc = client.documents().anchor(
        AnchorDocumentParams.builder()
                .documentHash("<64-char lowercase hex sha256>")
                .documentRef("Invoice #1042")
                .build());
System.out.println(doc.eventId);

// Or use the file helper (hashes + uploads in one call)
AnchorDocumentResponse anchored = client.documents().anchorFile(
        AnchorFileParams.builder()
                .file("./invoice.pdf")
                .documentRef("Invoice #1042")
                .build());

// Ingest an AI attestation
IngestAttestationResponse att = client.attestations().ingest(
        IngestAttestationParams.builder()
                .type("output")
                .input("Summarize this contract")
                .output("The contract states...")
                .modelProvider("openai")
                .modelName("gpt-4o")
                .modelVersion("2025-01-01")
                .userId("u_42")
                .sessionId("sess_4f9a")
                .build());
System.out.println(att.attestationId);
```

## Quick validation

Sanity-check that your API key works before wiring the SDK into a larger app:

```java
InvoanceClient client = new InvoanceClient();
ValidationResult result = client.validate();
if (!result.isValid()) {
    throw new IllegalStateException(
            "Invoance: " + result.getReason() + " (base: " + result.getBaseUrl() + ")");
}
```

`validate()` probes `GET /v1/me` (which requires no scopes, so any live key
passes), never throws, and returns a `ValidationResult`.

For the full introspection payload — organization, tenant, key scopes, and
rate limits — call `client.me()`, which returns the raw decoded JSON as a
`Map<String, Object>` and throws on failure:

```java
Map<String, Object> me = client.me();
System.out.println(me.get("organization"));
```

## Configuration

The client reads from environment variables automatically:

| Variable            | Required | Default                     |
|---------------------|----------|-----------------------------|
| `INVOANCE_API_KEY`  | Yes      | —                           |
| `INVOANCE_BASE_URL` | No       | `https://api.invoance.com`  |

You can also pass config explicitly:

```java
import java.time.Duration;

InvoanceClient client = new InvoanceClient(
        com.invoance.ClientConfig.builder()
                .apiKey("invoance_live_...")
                .timeout(Duration.ofSeconds(60))
                .build());
```

## Resources

Every resource hangs off the client as an accessor: `client.events()`, `client.documents()`,
`client.attestations()`, `client.traces()`, `client.audit()`. Methods return typed model objects
(fields are public, matching the wire JSON) and throw `InvoanceException` on failure.

List/verify calls take `...Params` builders; where a resource exposes a no-arg overload, it uses
default parameters. JSON bodies are plain `Map<String, Object>` (use `Map.of(...)`).

### Events

`client.events()` — [`Events.java`](src/main/java/com/invoance/resource/Events.java)

```java
// POST /events — ingest a compliance event.
IngestEventResponse ev = client.events().ingest(
        IngestEventParams.builder()
                .eventType("user.login")
                .payload(Map.of("user_id", "u_42"))
                .eventTime("2026-07-06T12:00:00Z")   // optional; defaults to server time
                .traceId("trc_...")                  // optional; attach to a trace
                .idempotencyKey("evt-once-001")      // optional; safe-retry key
                .build());
System.out.println(ev.eventId + " @ " + ev.ingestedAt);

// GET /events — paginated listing (no-arg overload lists with defaults).
ListEventsResponse page = client.events().list(
        ListEventsParams.builder()
                .page(1)
                .limit(50)
                .dateFrom("2026-07-01")
                .dateTo("2026-07-06")
                .eventType("user.login")
                .build());
for (EventListItem item : page.events) {
    System.out.println(item.eventId + " " + item.eventType + " " + item.eventHash);
}
System.out.println("total=" + page.total + " hasMore=" + page.hasMore);

// GET /events/:eventId — retrieve a single event.
ComplianceEvent one = client.events().get("evt_...");
System.out.println(one.eventType + " " + one.payloadHash);

// POST /events/:eventId/verify — hash verification. Provide exactly one of
// payloadHash (hex SHA-256) or payload (raw JSON; server canonicalizes + hashes).
VerifyEventResponse v1 = client.events().verify("evt_...",
        VerifyEventParams.ofPayloadHash("<64-char lowercase hex sha256>"));

VerifyEventResponse v2 = client.events().verify("evt_...",
        VerifyEventParams.ofPayload(Map.of("user_id", "u_42")));
System.out.println(v2.matchResult + " (" + v2.matchedField + ")");
```

### Documents

`client.documents()` — [`Documents.java`](src/main/java/com/invoance/resource/Documents.java)

```java
// POST /document/anchor — anchor a precomputed document hash.
AnchorDocumentResponse a = client.documents().anchor(
        AnchorDocumentParams.builder()
                .documentHash("<64-char lowercase hex sha256>")
                .documentRef("Invoice #1042")           // optional
                .eventType("invoice.finalized")         // optional
                .originalBytesB64("<base64 of file>")   // optional; store the original
                .metadata(Map.of("customer", "acme"))   // optional
                .traceId("trc_...")                     // optional
                .idempotencyKey("doc-once-001")         // optional
                .build());
System.out.println(a.eventId + " " + a.documentHash + " " + a.status);

// Convenience: hash + base64 a file, then anchor. Supply file(path) OR bytes(...).
AnchorDocumentResponse fromPath = client.documents().anchorFile(
        AnchorFileParams.builder()
                .file("./invoice.pdf")                  // documentRef defaults to basename
                .documentRef("Invoice #1042")           // optional override
                .build());

AnchorDocumentResponse fromBytes = client.documents().anchorFile(
        AnchorFileParams.builder()
                .bytes(rawContentBytes)
                .documentRef("blob")
                .skipOriginal(true)                     // hash only, don't upload bytes
                .build());

// GET /document — paginated listing (no-arg overload uses defaults).
ListDocumentsResponse docs = client.documents().list(
        ListDocumentsParams.builder()
                .page(1)
                .limit(50)
                .documentRef("Invoice")
                .build());
for (DocumentListItem d : docs.documents) {
    System.out.println(d.eventId + " " + d.documentRef);
}

// GET /document/:eventId — retrieve a single document.
DocumentEvent doc = client.documents().get("evt_...");
System.out.println(doc.documentHash + " hasOriginal=" + doc.hasOriginal);

// GET /document/:eventId/original — download the original bytes.
byte[] original = client.documents().getOriginal("evt_...");

// POST /document/:eventId/verify — hash verification.
VerifyDocumentResponse vr = client.documents().verify(
        "evt_...", "<64-char lowercase hex sha256>");
System.out.println(vr.matchResult + " anchored=" + vr.anchoredHash);
```

### AI Attestations

`client.attestations()` — [`Attestations.java`](src/main/java/com/invoance/resource/Attestations.java)

```java
// POST /ai/attestations — anchor an AI attestation.
IngestAttestationResponse att = client.attestations().ingest(
        IngestAttestationParams.builder()
                .type("output")
                .input("Summarize this contract")
                .output("The contract states...")
                .modelProvider("openai")
                .modelName("gpt-4o")
                .modelVersion("2025-01-01")
                .userId("u_42")                          // optional subject field
                .sessionId("sess_4f9a")                  // optional subject field
                .subjectField("department", "legal")     // optional extra subject key
                .traceId("trc_...")                      // optional
                .idempotencyKey("att-once-001")          // optional
                .build());
System.out.println(att.attestationId + " " + att.status);

// GET /ai/attestations — paginated listing (no-arg overload uses defaults).
ListAttestationsResponse list = client.attestations().list(
        ListAttestationsParams.builder()
                .page(1)
                .limit(50)
                .attestationType("output")
                .modelProvider("openai")
                .build());
for (AttestationListItem it : list.attestations) {
    System.out.println(it.attestationId + " " + it.modelName);
}

// GET /ai/attestations/:id — retrieve a single attestation.
AiAttestation a = client.attestations().get("att_...");
System.out.println(a.attestationHash + " " + a.signatureAlg);

// POST /ai/attestations/:id/verify — hash verification.
VerifyAttestationResponse vr = client.attestations().verify(
        "att_...", "<64-char lowercase hex sha256>");
System.out.println(vr.matchResult + " (" + vr.matchedField + ")");

// GET /ai/attestations/:id/raw — the raw canonical JSON payload as a Map.
Map<String, Object> raw = client.attestations().getRaw("att_...");

// Verify by raw payload — hashes client-side, then calls verify. Pass the exact
// "Raw immutable record" string from the dashboard (key order is preserved).
VerifyAttestationResponse vp = client.attestations().verifyPayload("att_...", rawJsonString);
// Overloads also accept byte[] (UTF-8 JSON) or Map<String, Object> (insertion order).

// Verify the Ed25519 signature entirely client-side (no trust in the server).
SignatureVerificationResult sig = client.attestations().verifySignature("att_...");
System.out.println(sig.isValid() + " " + sig.getReason());
System.out.println(sig.getSignedData());   // parsed JSON covered by the signature, or null
```

> **Note:** for `verifyPayload`, pass the raw JSON string exactly as shown in the dashboard's
> "Raw immutable record" viewer. Key order is preserved (not sorted) because the backend hashes
> with struct field order. The `Map` overload uses iteration order — only use it when that order
> matches the server's field order (`type`, `payload`, `context`, `subject`).

### Traces

`client.traces()` — [`Traces.java`](src/main/java/com/invoance/resource/Traces.java)

```java
// POST /traces — create a new trace.
CreateTraceResponse trace = client.traces().create(
        CreateTraceParams.builder()
                .label("Batch 2026-07")
                .metadata(Map.of("customer", "acme"))   // optional
                .build());
System.out.println(trace.traceId + " " + trace.status);

// GET /traces — paginated listing; status ∈ open|sealed (no-arg overload uses defaults).
ListTracesResponse traces = client.traces().list(
        ListTracesParams.builder()
                .page(1)
                .limit(50)
                .status("open")
                .build());
for (TraceListItem t : traces.traces) {
    System.out.println(t.traceId + " " + t.label + " (" + t.eventCount + ")");
}

// GET /traces/:traceId — detail with paginated events (no-arg overload uses defaults).
TraceDetail detail = client.traces().get("trc_...",
        GetTraceParams.builder()
                .eventPage(1)
                .eventLimit(50)
                .build());
System.out.println(detail.status + " compositeHash=" + detail.compositeHash);
for (TraceEventSummary e : detail.events) { /* ... */ }

// DELETE /traces/:traceId — delete an empty open trace.
DeleteTraceResponse del = client.traces().delete("trc_...");
System.out.println("deleted=" + del.deleted);

// POST /traces/:traceId/seal — seal a trace (async, returns 202).
SealTraceResponse sealed = client.traces().seal("trc_...");
System.out.println(sealed.status + " " + sealed.message);

// GET /traces/:traceId/proof — proof bundle as JSON (sealed traces only).
TraceProofBundle proof = client.traces().proof("trc_...");
System.out.println(proof.compositeHash + " events=" + proof.eventCount);

// GET /traces/:traceId/proof/pdf — proof bundle as raw PDF bytes (sealed traces only).
byte[] pdf = client.traces().proofPdf("trc_...");
```

### Audit logs

`client.audit()` — [`Audit.java`](src/main/java/com/invoance/resource/Audit.java). Five sub-resources:
`events()`, `orgs()`, `streams()`, `portalSessions()`, `exports()`. These endpoints return
`Map<String, Object>` (string keys matching the wire JSON) except `events().get()`/`events().list()`,
which return typed models.

```java
// ── Orgs: client.audit().orgs() ──────────────────────────────
client.audit().orgs().create(
        CreateAuditOrgParams.builder()
                .organizationId("org_1")
                .name("Acme")               // optional
                .build());
Map<String, Object> orgs = client.audit().orgs().list();
Map<String, Object> integrity = client.audit().orgs().integrity("org_1");
client.audit().orgs().setRetention("org_1", 365);   // PUT retention, days

// ── Events: client.audit().events() ──────────────────────────
// POST /audit/events — append one signed event. Returns the signed event as a Map.
Map<String, Object> ingested = client.audit().events().ingest(
        IngestAuditEventParams.builder()
                .organizationId("org_1")
                .action("invoice.approved")
                .actor(Map.of("type", "user", "id", "u_1"))
                .targets(List.of(Map.of("type", "invoice", "id", "inv_9")))
                .context(Map.of("ip", "10.0.0.1"))   // optional
                .metadata(Map.of("note", "manual"))  // optional
                .occurredAt("2026-07-06T12:00:00.000Z") // optional; defaults to now
                .idempotencyKey("idem-...")          // optional; auto-derived if absent
                .build());

// GET /audit/events — keyset-paginated listing (no-arg overload uses defaults).
ListAuditEventsResponse events = client.audit().events().list(
        ListAuditEventsParams.builder()
                .organizationId("org_1")
                .actions("invoice.approved,invoice.rejected")
                .actorId("u_1")
                .targetId("inv_9")
                .rangeStart("2026-07-01T00:00:00Z")
                .rangeEnd("2026-07-06T00:00:00Z")
                .limit(100)
                .cursor(null)
                .build());
for (AuditEvent e : events.events) {
    System.out.println(e.id + " " + e.action);
}
String next = events.nextCursor;

// GET /audit/events/:id — retrieve a single event (typed).
AuditEvent evt = client.audit().events().get("aevt_...");

// GET /audit/events/:id/verify — server-side verify against the pinned key.
Map<String, Object> serverVerify = client.audit().events().verify("aevt_...");

// ── Streams: client.audit().streams() ────────────────────────
// Create a webhook stream; the signing secret is returned ONCE.
Map<String, Object> stream = client.audit().streams().create("org_1",
        CreateAuditStreamParams.builder()
                .url("https://siem.example/hook")
                .type("webhook")                     // optional; defaults to "webhook"
                .build());
client.audit().streams().list("org_1");
client.audit().streams().test("org_1", "stream_...");
client.audit().streams().delete("org_1", "stream_...");

// ── Portal sessions: client.audit().portalSessions() ─────────
// Mint a one-time hosted-viewer link.
Map<String, Object> portal = client.audit().portalSessions().create(
        CreatePortalSessionParams.builder()
                .organizationId("org_1")
                .intent("audit_logs")                // "audit_logs" or "log_streams"
                .sessionDurationSeconds(3600)        // optional
                .linkDurationSeconds(600)            // optional
                .build());

// ── Exports: client.audit().exports() ────────────────────────
// Queue an async CSV/NDJSON export job.
Map<String, Object> export = client.audit().exports().create(
        CreateAuditExportParams.builder()
                .organizationId("org_1")
                .format("csv")                       // csv | ndjson
                .filters(Map.of("action", "invoice.approved")) // optional
                .build());
// Poll; when status == "ready" the response has download_url.
Map<String, Object> job = client.audit().exports().get("exp_...");
```

## Error handling

Every error the SDK raises — API responses, network failures, client-side validation — extends `InvoanceException`:

```java
import com.invoance.exception.*;

try {
    client.events().ingest(
            IngestEventParams.builder().eventType("user.login").payload(Map.of()).build());
} catch (AuthenticationException e) {
    // 401 — bad API key
} catch (QuotaExceededException e) {
    System.out.println("rate limited, retry in " + e.getRetryAfterSeconds() + "s");
} catch (ValidationException e) {
    // 400 from server, or client-side input validation failure
} catch (TimeoutException e) {
    // request exceeded the configured timeout
} catch (NetworkException e) {
    // DNS/connection/TLS failure before a response
} catch (InvoanceException e) {
    // any other API or transport failure
}
```

Common hex-SHA-256 fields (`documentHash`, `payloadHash`, `contentHash`) are validated client-side — passing a malformed hash throws `ValidationException` before a request is sent.

## Offline verification

The SDK can verify signatures entirely client-side, no server round-trip:

```java
import com.invoance.AuditVerify;
import com.invoance.model.*;

// Audit-log event (Ed25519 over the canonical invoance.audit/1 form).
// verifyAuditEvent takes a Map — pass the event body from ingest(), or an event
// pulled straight from the API's raw Map surface.
Map<String, Object> event = client.audit().events().ingest(
        IngestAuditEventParams.builder()
                .organizationId("org_1")
                .action("invoice.approved")
                .actor(Map.of("type", "user", "id", "u_1"))
                .build());
AuditVerifyResult r = AuditVerify.verifyAuditEvent(event);                 // key from event
AuditVerifyResult r2 = AuditVerify.verifyAuditEvent(event, pinnedHexKey);  // pinned key
System.out.println(r.isValid() + " keySource=" + r.getKeySource());

// AI attestation.
SignatureVerificationResult sr = client.attestations().verifySignature("att_...");
System.out.println(sr.isValid());
```

Pinning against the tenant's registered public key (the second `verifyAuditEvent` argument) is what
turns the check into a real tamper guarantee — otherwise it only proves the payload is internally
consistent with the key embedded in the event.

## Examples

See the `examples/` directory. Each is a standalone `main` class. Run them with the SDK on the classpath, e.g. after `./gradlew build`:

```bash
javac -cp "build/libs/invoance-0.1.0.jar:<jackson jars>" examples/Quickstart.java
java  -cp ".:build/libs/invoance-0.1.0.jar:<jackson jars>" Quickstart
```

## License

MIT
