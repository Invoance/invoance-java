package com.invoance.internal;

import com.invoance.exception.ValidationException;

import java.util.regex.Pattern;

/**
 * Shared client-side input validators.
 *
 * @internal
 */
public final class Validate {

    private static final Pattern HEX_SHA256 = Pattern.compile("^[0-9a-f]{64}$");

    private Validate() {}

    /**
     * Validate that a string is a 64-character lowercase hex SHA-256 digest.
     * Throws {@link ValidationException} with a helpful message when it isn't.
     */
    public static void assertSha256Hex(String fieldName, String value) {
        if (value == null) {
            throw new ValidationException(
                    fieldName + " must be a string containing a 64-char hex SHA-256 digest (got null)");
        }
        if (value.length() != 64) {
            throw new ValidationException(
                    fieldName + " must be 64 hex chars (got " + value.length() + " chars)");
        }
        if (!HEX_SHA256.matcher(value).matches()) {
            String head = value.length() > 16 ? value.substring(0, 16) : value;
            throw new ValidationException(
                    fieldName + " must be lowercase hex [0-9a-f]; \"" + head + "…\" is not");
        }
    }
}
