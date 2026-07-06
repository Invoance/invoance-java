package com.invoance;

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SDK configuration.
 *
 * <p>All fields are optional. When {@code apiKey} / {@code baseUrl} are omitted the SDK
 * reads from environment variables:
 *
 * <ul>
 *   <li>{@code INVOANCE_API_KEY}  — API key (required)</li>
 *   <li>{@code INVOANCE_BASE_URL} — API host (defaults to {@code https://api.invoance.com})</li>
 * </ul>
 *
 * <p>Immutable; build via {@link #builder()}.
 */
public final class ClientConfig {

    /** Default base URL when neither the config nor {@code INVOANCE_BASE_URL} is set. */
    public static final String DEFAULT_BASE_URL = "https://api.invoance.com";
    /** Default request timeout (30 seconds). */
    public static final Duration DEFAULT_TIMEOUT = Duration.ofMillis(30_000);
    /** Default API version prefix. */
    public static final String DEFAULT_API_VERSION = "v1";

    /** Environment variable read for the API key when not set explicitly. */
    public static final String ENV_API_KEY = "INVOANCE_API_KEY";
    /** Environment variable read for the base URL when not set explicitly. */
    public static final String ENV_BASE_URL = "INVOANCE_BASE_URL";

    private final String apiKey;
    private final String baseUrl;
    private final String apiVersion;
    private final Duration timeout;
    private final String idempotencyKey;
    private final Map<String, String> extraHeaders;

    private ClientConfig(Builder b) {
        this.apiKey = b.apiKey;
        this.baseUrl = b.baseUrl;
        this.apiVersion = b.apiVersion;
        this.timeout = b.timeout;
        this.idempotencyKey = b.idempotencyKey;
        this.extraHeaders = b.extraHeaders == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(b.extraHeaders));
    }

    /** Your Invoance API key, or {@code null} to fall back to {@code INVOANCE_API_KEY}. */
    public String apiKey() {
        return apiKey;
    }

    /** API host override, or {@code null} to fall back to env / default. */
    public String baseUrl() {
        return baseUrl;
    }

    /** API version prefix (e.g. {@code "v1"}), or {@code null} for the default. */
    public String apiVersion() {
        return apiVersion;
    }

    /** Request timeout, or {@code null} for the default. */
    public Duration timeout() {
        return timeout;
    }

    /** Default idempotency key sent with every mutating request, or {@code null}. */
    public String idempotencyKey() {
        return idempotencyKey;
    }

    /** Additional headers merged into every request (never {@code null}). */
    public Map<String, String> extraHeaders() {
        return extraHeaders;
    }

    /** A fresh, empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link ClientConfig}. */
    public static final class Builder {
        private String apiKey;
        private String baseUrl;
        private String apiVersion;
        private Duration timeout;
        private String idempotencyKey;
        private Map<String, String> extraHeaders;

        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder apiVersion(String apiVersion) {
            this.apiVersion = apiVersion;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public Builder idempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
            return this;
        }

        public Builder extraHeaders(Map<String, String> extraHeaders) {
            this.extraHeaders = extraHeaders;
            return this;
        }

        public Builder header(String name, String value) {
            if (this.extraHeaders == null) {
                this.extraHeaders = new LinkedHashMap<>();
            }
            this.extraHeaders.put(name, value);
            return this;
        }

        public ClientConfig build() {
            return new ClientConfig(this);
        }
    }
}
