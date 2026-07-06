package com.invoance;

import com.invoance.exception.ValidationException;
import com.invoance.internal.Validate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidateTest {

    private static final String VALID = "a".repeat(64);

    @Test
    void acceptsLowercaseHex64() {
        assertDoesNotThrow(() -> Validate.assertSha256Hex("documentHash", VALID));
        assertDoesNotThrow(() -> Validate.assertSha256Hex(
                "documentHash", "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"));
    }

    @Test
    void rejectsWrongLength() {
        assertThrows(ValidationException.class,
                () -> Validate.assertSha256Hex("documentHash", "abc"));
    }

    @Test
    void rejectsUppercase() {
        assertThrows(ValidationException.class,
                () -> Validate.assertSha256Hex("documentHash", "A".repeat(64)));
    }

    @Test
    void rejectsNonHex() {
        String almost = "g".repeat(64);
        assertThrows(ValidationException.class,
                () -> Validate.assertSha256Hex("documentHash", almost));
    }

    @Test
    void rejectsNull() {
        assertThrows(ValidationException.class,
                () -> Validate.assertSha256Hex("documentHash", null));
    }
}
