package com.invoance.internal;

import com.invoance.exception.AuthenticationException;
import com.invoance.exception.ConflictException;
import com.invoance.exception.ForbiddenException;
import com.invoance.exception.InvoanceException;
import com.invoance.exception.NotFoundException;
import com.invoance.exception.QuotaExceededException;
import com.invoance.exception.RequestContext;
import com.invoance.exception.ServerException;
import com.invoance.exception.ValidationException;

import java.util.Map;

/**
 * Maps HTTP status codes to the SDK exception hierarchy.
 *
 * @internal
 */
public final class Errors {

    private Errors() {}

    /**
     * No-op on 2xx. Otherwise throws the {@link InvoanceException} subclass mapped
     * from the status code, mirroring the reference SDK's {@code throwForStatus}.
     */
    public static void throwForStatus(
            int statusCode,
            Map<String, Object> body,
            RequestContext request,
            Double retryAfterSeconds) {
        if (statusCode >= 200 && statusCode < 300) {
            return;
        }

        Map<String, Object> b = body;
        String errorCode = "unknown";
        String serverMessage = null;
        if (b != null) {
            Object err = b.get("error");
            if (err instanceof String) {
                errorCode = (String) err;
            }
            Object msg = b.get("message");
            if (msg instanceof String) {
                serverMessage = (String) msg;
            }
        }

        String describe = request == null ? "" : " on " + request.getMethod() + " " + request.getPath();

        String message;
        if (serverMessage != null) {
            message = serverMessage;
        } else if (statusCode == 429 && retryAfterSeconds != null) {
            message = "HTTP 429" + describe + " — rate limited, retry after "
                    + formatSeconds(retryAfterSeconds) + "s";
        } else {
            message = "HTTP " + statusCode + describe + " (no response body)";
        }

        throw build(statusCode, message, errorCode, b, request, retryAfterSeconds);
    }

    private static InvoanceException build(
            int statusCode,
            String message,
            String errorCode,
            Map<String, Object> body,
            RequestContext request,
            Double retryAfterSeconds) {
        switch (statusCode) {
            case 400:
                return new ValidationException(message, statusCode, errorCode, body, request, retryAfterSeconds, null);
            case 401:
                return new AuthenticationException(message, statusCode, errorCode, body, request, retryAfterSeconds, null);
            case 403:
                return new ForbiddenException(message, statusCode, errorCode, body, request, retryAfterSeconds, null);
            case 404:
                return new NotFoundException(message, statusCode, errorCode, body, request, retryAfterSeconds, null);
            case 409:
                return new ConflictException(message, statusCode, errorCode, body, request, retryAfterSeconds, null);
            case 429:
                return new QuotaExceededException(message, statusCode, errorCode, body, request, retryAfterSeconds, null);
            default:
                if (statusCode >= 500) {
                    return new ServerException(message, statusCode, errorCode, body, request, retryAfterSeconds, null);
                }
                return new InvoanceException(message, statusCode, errorCode, body, request, retryAfterSeconds, null);
        }
    }

    /**
     * Render a retry-after value the way JS number formatting would: an integral
     * value prints without a trailing {@code .0}.
     */
    static String formatSeconds(double v) {
        if (v == Math.rint(v) && !Double.isInfinite(v)) {
            return Long.toString((long) v);
        }
        return Double.toString(v);
    }
}
