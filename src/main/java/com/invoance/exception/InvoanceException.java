package com.invoance.exception;

import java.util.Map;

/**
 * Base type for every error the SDK raises — API responses, network failures,
 * and client-side validation — so a single {@code catch (InvoanceException e)}
 * catches anything the SDK throws.
 */
public class InvoanceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Integer statusCode;
    private final String errorCode;
    private final Map<String, Object> responseBody;
    private final RequestContext requestContext;
    private final Double retryAfterSeconds;

    public InvoanceException(String message) {
        this(message, null, null, null, null, null, null);
    }

    public InvoanceException(String message, Throwable cause) {
        this(message, null, null, null, null, null, cause);
    }

    public InvoanceException(
            String message,
            Integer statusCode,
            String errorCode,
            Map<String, Object> responseBody,
            RequestContext requestContext,
            Double retryAfterSeconds,
            Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
        this.responseBody = responseBody;
        this.requestContext = requestContext;
        this.retryAfterSeconds = retryAfterSeconds;
    }

    /** HTTP status code, or {@code null} for transport/validation errors. */
    public Integer getStatusCode() {
        return statusCode;
    }

    /** The {@code error} field from the response body, or {@code null}. */
    public String getErrorCode() {
        return errorCode;
    }

    /** The parsed JSON response body, or {@code null}. */
    public Map<String, Object> getResponseBody() {
        return responseBody;
    }

    /** The request that produced this error, or {@code null}. */
    public RequestContext getRequestContext() {
        return requestContext;
    }

    /** Seconds to wait before retrying (from the {@code Retry-After} header), or {@code null}. */
    public Double getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
