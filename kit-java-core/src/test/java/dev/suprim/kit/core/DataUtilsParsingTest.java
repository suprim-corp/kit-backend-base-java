package dev.suprim.kit.core;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class DataUtilsParsingTest {

    // trim tests
    @Test
    void trim_shouldRemoveWhitespace() {
        assertEquals("test", DataUtils.trim("  test  "));
    }

    @Test
    void trim_shouldHandleNull() {
        assertNull(DataUtils.trim(null));
    }

    // parseIntOrNull tests
    @Test
    void parseIntOrNull_shouldParseValidInteger() {
        assertEquals(123, DataUtils.parseIntOrNull("123"));
    }

    @Test
    void parseIntOrNull_shouldParseNegativeInteger() {
        assertEquals(-123, DataUtils.parseIntOrNull("-123"));
    }

    @Test
    void parseIntOrNull_shouldTrimWhitespace() {
        assertEquals(123, DataUtils.parseIntOrNull("  123  "));
    }

    @Test
    void parseIntOrNull_shouldReturnNullForInvalid() {
        assertNull(DataUtils.parseIntOrNull("abc"));
    }

    @Test
    void parseIntOrNull_shouldReturnNullForNull() {
        assertNull(DataUtils.parseIntOrNull(null));
    }

    @Test
    void parseIntOrNull_shouldReturnNullForBlank() {
        assertNull(DataUtils.parseIntOrNull("   "));
    }

    // parseLongOrNull tests
    @Test
    void parseLongOrNull_shouldParseValidLong() {
        assertEquals(123456789L, DataUtils.parseLongOrNull("123456789"));
    }

    @Test
    void parseLongOrNull_shouldReturnNullForInvalid() {
        assertNull(DataUtils.parseLongOrNull("abc"));
    }

    @Test
    void parseLongOrNull_shouldReturnNullForNull() {
        assertNull(DataUtils.parseLongOrNull(null));
    }

    @Test
    void parseLongOrNull_shouldReturnNullForBlank() {
        assertNull(DataUtils.parseLongOrNull("   "));
    }

    // parseDoubleOrNull tests
    @Test
    void parseDoubleOrNull_shouldParseValidDouble() {
        assertEquals(123.45, DataUtils.parseDoubleOrNull("123.45"));
    }

    @Test
    void parseDoubleOrNull_shouldReturnNullForInvalid() {
        assertNull(DataUtils.parseDoubleOrNull("abc"));
    }

    @Test
    void parseDoubleOrNull_shouldReturnNullForNull() {
        assertNull(DataUtils.parseDoubleOrNull(null));
    }

    @Test
    void parseDoubleOrNull_shouldReturnNullForBlank() {
        assertNull(DataUtils.parseDoubleOrNull("   "));
    }

    // parseBooleanOrNull tests
    @Test
    void parseBooleanOrNull_shouldReturnTrueForTrueValues() {
        assertTrue(DataUtils.parseBooleanOrNull("true"));
        assertTrue(DataUtils.parseBooleanOrNull("TRUE"));
        assertTrue(DataUtils.parseBooleanOrNull("1"));
        assertTrue(DataUtils.parseBooleanOrNull("yes"));
        assertTrue(DataUtils.parseBooleanOrNull("YES"));
        assertTrue(DataUtils.parseBooleanOrNull("on"));
        assertTrue(DataUtils.parseBooleanOrNull("ON"));
    }

    @Test
    void parseBooleanOrNull_shouldReturnFalseForFalseValues() {
        assertFalse(DataUtils.parseBooleanOrNull("false"));
        assertFalse(DataUtils.parseBooleanOrNull("0"));
        assertFalse(DataUtils.parseBooleanOrNull("no"));
        assertFalse(DataUtils.parseBooleanOrNull("off"));
    }

    @Test
    void parseBooleanOrNull_shouldReturnNullForInvalidValue() {
        assertNull(DataUtils.parseBooleanOrNull("random"));
    }

    @Test
    void parseBooleanOrNull_shouldReturnNullForNull() {
        assertNull(DataUtils.parseBooleanOrNull(null));
    }

    @Test
    void parseBooleanOrNull_shouldReturnNullForBlank() {
        assertNull(DataUtils.parseBooleanOrNull("   "));
    }

    @Test
    void caseConversion_shouldUseRootLocale() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals("i", DataUtils.toLowerCase("I"));
            assertEquals("I", DataUtils.toUpperCase("i"));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    void privateConstructor_shouldThrowException() throws Exception {
        Constructor<DataUtils> constructor = DataUtils.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        assertThrows(InvocationTargetException.class, constructor::newInstance);
    }
}
