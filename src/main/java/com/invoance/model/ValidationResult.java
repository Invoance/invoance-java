package com.invoance.model;

/** Outcome of {@link com.invoance.InvoanceClient#validate()}. */
public final class ValidationResult {
    private final boolean valid;
    private final String reason;
    private final String baseUrl;

    public ValidationResult(boolean valid, String reason, String baseUrl) {
        this.valid = valid;
        this.reason = reason;
        this.baseUrl = baseUrl;
    }

    /** {@code true} when the API key was accepted by the server (2xx, 403, or 429). */
    public boolean isValid() {
        return valid;
    }

    /** Human-readable detail, or {@code null} on a clean success. */
    public String getReason() {
        return reason;
    }

    /** The base URL that was probed. */
    public String getBaseUrl() {
        return baseUrl;
    }
}
