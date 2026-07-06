package com.invoance.exception;

import java.util.Map;

/** See {@link InvoanceException}. */
public class NotFoundException extends InvoanceException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public NotFoundException(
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
