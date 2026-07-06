package com.invoance.internal;

import com.invoance.ClientConfig;

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Config with all defaults and environment fallbacks applied.
 *
 * @internal
 */
public final class ResolvedConfig {
    public final String apiKey;
    public final String baseUrl;
    public final String apiVersion;
    public final Duration timeout;
    public final String idempotencyKey;
    public final Map<String, String> extraHeaders;

    private ResolvedConfig(
            String apiKey,
            String baseUrl,
            String apiVersion,
            Duration timeout,
            String idempotencyKey,
            Map<String, String> extraHeaders) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.apiVersion = apiVersion;
        this.timeout = timeout;
        this.idempotencyKey = idempotencyKey;
        this.extraHeaders = extraHeaders;
    }

    /** Resolve a {@link ClientConfig} against defaults and the process environment. */
    public static ResolvedConfig resolve(ClientConfig cfg) {
        return resolve(cfg, System.getenv());
    }

    /** Resolve against an explicit environment map — used by tests. */
    public static ResolvedConfig resolve(ClientConfig cfg, Map<String, String> env) {
        String apiKey = firstNonEmpty(
                cfg == null ? null : cfg.apiKey(),
                env.get(ClientConfig.ENV_API_KEY));
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException(
                    "apiKey is required. Pass it explicitly or set the "
                            + ClientConfig.ENV_API_KEY + " environment variable.");
        }

        String rawBase = firstNonEmpty(
                cfg == null ? null : cfg.baseUrl(),
                env.get(ClientConfig.ENV_BASE_URL));
        if (rawBase == null || rawBase.isEmpty()) {
            rawBase = ClientConfig.DEFAULT_BASE_URL;
        }
        String baseUrl = stripTrailingSlashes(rawBase);

        String rawVersion = cfg == null ? null : cfg.apiVersion();
        if (rawVersion == null) {
            rawVersion = ClientConfig.DEFAULT_API_VERSION;
        }
        String apiVersion = stripSurroundingSlashes(rawVersion);

        Duration timeout = cfg == null || cfg.timeout() == null
                ? ClientConfig.DEFAULT_TIMEOUT
                : cfg.timeout();

        String idempotencyKey = cfg == null ? null : cfg.idempotencyKey();

        Map<String, String> extra = new LinkedHashMap<>();
        if (cfg != null && cfg.extraHeaders() != null) {
            extra.putAll(cfg.extraHeaders());
        }

        return new ResolvedConfig(
                apiKey, baseUrl, apiVersion, timeout, idempotencyKey,
                Collections.unmodifiableMap(extra));
    }

    private static String firstNonEmpty(String a, String b) {
        if (a != null && !a.isEmpty()) {
            return a;
        }
        return b;
    }

    static String stripTrailingSlashes(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '/') {
            end--;
        }
        return s.substring(0, end);
    }

    static String stripSurroundingSlashes(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) == '/') {
            start++;
        }
        while (end > start && s.charAt(end - 1) == '/') {
            end--;
        }
        return s.substring(start, end);
    }
}
