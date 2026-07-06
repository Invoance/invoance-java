# Examples

Each file is a standalone `public static void main` class.

Build the SDK first so its jar and dependencies are available:

```bash
./gradlew build
```

Then compile and run an example against the built jar plus Jackson. The simplest
way to assemble the classpath is to let Gradle print it:

```bash
CP=$(./gradlew -q printRuntimeClasspath 2>/dev/null || true)
# Or point at your local Maven/Gradle cache jars for jackson-databind,
# jackson-core, and jackson-annotations, plus build/libs/invoance-0.1.0.jar.

javac -cp "build/libs/invoance-0.1.0.jar:$CP" -d /tmp/inv-ex examples/Quickstart.java
java  -cp "/tmp/inv-ex:build/libs/invoance-0.1.0.jar:$CP" Quickstart
```

All examples read `INVOANCE_API_KEY` (and optionally `INVOANCE_BASE_URL`) from
the environment:

```bash
export INVOANCE_API_KEY=invoance_live_...
```

| Example                          | What it shows                                   |
|----------------------------------|-------------------------------------------------|
| `Quickstart.java`                | validate + ingest a compliance event            |
| `AnchorDocument.java`            | hash + upload a file with `anchorFile`          |
| `VerifyAttestationSignature.java`| offline Ed25519 verify of an attestation        |
| `AuditIngestAndVerify.java`      | append an audit event + offline verify          |
| `TraceLifecycle.java`            | create a trace, attach an event, seal it        |
