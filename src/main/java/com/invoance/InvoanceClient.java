package com.invoance;

import com.invoance.exception.AuthenticationException;
import com.invoance.exception.ForbiddenException;
import com.invoance.exception.InvoanceException;
import com.invoance.exception.NetworkException;
import com.invoance.exception.QuotaExceededException;
import com.invoance.exception.TimeoutException;
import com.invoance.internal.Http;
import com.invoance.internal.ResolvedConfig;
import com.invoance.model.ValidationResult;
import com.invoance.resource.Attestations;
import com.invoance.resource.Audit;
import com.invoance.resource.Documents;
import com.invoance.resource.Events;
import com.invoance.resource.Traces;

import java.util.Map;

/**
 * Top-level SDK client — synchronous.
 *
 * <pre>{@code
 * // Reads INVOANCE_API_KEY and INVOANCE_BASE_URL from the environment
 * InvoanceClient client = new InvoanceClient();
 *
 * // Or configure explicitly
 * InvoanceClient client = InvoanceClient.builder()
 *     .apiKey("inv_live_abc123")
 *     .build();
 *
 * IngestEventResponse ev = client.events().ingest(
 *     IngestEventParams.builder()
 *         .eventType("user.login")
 *         .payload(Map.of("userId", "u_42"))
 *         .build());
 * }</pre>
 */
public final class InvoanceClient {

    private final Events events;
    private final Documents documents;
    private final Attestations attestations;
    private final Traces traces;
    private final Audit audit;
    private final ResolvedConfig config;
    private final Http transport;

    /** Construct reading config from environment variables. */
    public InvoanceClient() {
        this(ClientConfig.builder().build());
    }

    /** Construct from an explicit {@link ClientConfig} (env fallbacks still apply). */
    public InvoanceClient(ClientConfig config) {
        this.config = ResolvedConfig.resolve(config);
        this.transport = new Http(this.config);
        this.events = new Events(transport);
        this.documents = new Documents(transport);
        this.attestations = new Attestations(transport);
        this.traces = new Traces(transport);
        this.audit = new Audit(transport);
    }

    /** A fluent builder that delegates to {@link ClientConfig.Builder}. */
    public static ClientConfig.Builder builder() {
        return ClientConfig.builder();
    }

    public Events events() {
        return events;
    }

    public Documents documents() {
        return documents;
    }

    public Attestations attestations() {
        return attestations;
    }

    public Traces traces() {
        return traces;
    }

    public Audit audit() {
        return audit;
    }

    /**
     * Fetch {@code GET /v1/me} — introspection for the current API key. Returns
     * the raw decoded JSON: {@code valid}, {@code organization}, {@code tenant},
     * {@code api_key} (including {@code scopes}), and {@code limits}. Requires no
     * scopes; any authenticated key succeeds. Throws the mapped
     * {@link InvoanceException} subclass on failure.
     */
    public Map<String, Object> me() {
        return transport.getRaw("/me");
    }

    /**
     * Probe {@code GET /v1/me} to confirm the API key works. The endpoint
     * requires no scopes, so a key limited to e.g. {@code audit:*} validates
     * cleanly. Never throws — every failure mode is folded into a
     * {@link ValidationResult}.
     */
    public ValidationResult validate() {
        String baseUrl = config.baseUrl;
        try {
            me();
            return new ValidationResult(true, null, baseUrl);
        } catch (AuthenticationException e) {
            return new ValidationResult(false,
                    "Authentication failed — check INVOANCE_API_KEY", baseUrl);
        } catch (ForbiddenException e) {
            return new ValidationResult(true,
                    "API key authenticated but the request was blocked by an IP access rule", baseUrl);
        } catch (QuotaExceededException e) {
            return new ValidationResult(true,
                    "API key authenticated but currently rate limited", baseUrl);
        } catch (NetworkException | TimeoutException e) {
            return new ValidationResult(false, "Server unreachable: " + e.getMessage(), baseUrl);
        } catch (InvoanceException e) {
            return new ValidationResult(false, e.getMessage(), baseUrl);
        }
    }
}
