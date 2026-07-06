package com.invoance;

import com.invoance.exception.AuthenticationException;
import com.invoance.exception.ConflictException;
import com.invoance.exception.ForbiddenException;
import com.invoance.exception.InvoanceException;
import com.invoance.exception.NotFoundException;
import com.invoance.exception.QuotaExceededException;
import com.invoance.exception.RequestContext;
import com.invoance.exception.ServerException;
import com.invoance.exception.ValidationException;
import com.invoance.internal.Errors;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class ErrorMappingTest {

    private static InvoanceException capture(int status, Map<String, Object> body, Double retryAfter) {
        RequestContext rc = new RequestContext("POST", "/events");
        return assertThrows(InvoanceException.class,
                () -> Errors.throwForStatus(status, body, rc, retryAfter));
    }

    @Test
    void statusMapsToSubclass() {
        assertInstanceOf(ValidationException.class, capture(400, null, null));
        assertInstanceOf(AuthenticationException.class, capture(401, null, null));
        assertInstanceOf(ForbiddenException.class, capture(403, null, null));
        assertInstanceOf(NotFoundException.class, capture(404, null, null));
        assertInstanceOf(ConflictException.class, capture(409, null, null));
        assertInstanceOf(QuotaExceededException.class, capture(429, null, null));
        assertInstanceOf(ServerException.class, capture(500, null, null));
        assertInstanceOf(ServerException.class, capture(503, null, null));
    }

    @Test
    void unmappedFourxxIsBaseError() {
        InvoanceException e = capture(418, null, null);
        assertEquals(InvoanceException.class, e.getClass());
    }

    @Test
    void twoXxDoesNotThrow() {
        assertDoesNotThrow(() -> Errors.throwForStatus(200, null, null, null));
        assertDoesNotThrow(() -> Errors.throwForStatus(204, null, null, null));
    }

    @Test
    void carriesErrorCodeAndMessageFromBody() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "quota_exceeded");
        body.put("message", "Out of quota");
        InvoanceException e = capture(429, body, 12.0);
        assertEquals("quota_exceeded", e.getErrorCode());
        assertEquals("Out of quota", e.getMessage());
        assertEquals(429, e.getStatusCode());
        assertEquals(12.0, e.getRetryAfterSeconds());
    }

    @Test
    void rateLimitMessageWhenNoBodyMessage() {
        InvoanceException e = capture(429, null, 5.0);
        assertEquals("HTTP 429 on POST /events — rate limited, retry after 5s", e.getMessage());
        assertEquals("unknown", e.getErrorCode());
    }

    @Test
    void noBodyMessage() {
        InvoanceException e = capture(500, null, null);
        assertEquals("HTTP 500 on POST /events (no response body)", e.getMessage());
    }
}
