package com.invoance.exception;

import java.util.Map;

/** See {@link InvoanceException}. */
public class QuotaExceededException extends InvoanceException {

    private static final long serialVersionUID = 1L;

    public QuotaExceededException(String message) {
        super(message);
    }

    public QuotaExceededException(String message, Throwable cause) {
        super(message, cause);
    }

    public QuotaExceededException(
            String message,
            Integer statusCode,
            String errorCode,
            Map<String, Object> responseBody,
            RequestContext requestContext,
            Double retryAfterSeconds,
            Throwable cause) {
        super(message, statusCode, errorCode, responseBody, requestContext, retryAfterSeconds, cause);
    }
}
