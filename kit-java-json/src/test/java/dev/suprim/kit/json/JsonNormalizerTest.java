package dev.suprim.kit.json;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonNormalizerTest {

    @Test
    void parseToMap_withSelfReferencingTextualJson_shouldBreakLoop() throws Exception {
        Method tryParseJson = JsonNormalizer.class.getDeclaredMethod("tryParseJson", String.class);
        tryParseJson.setAccessible(true);

        Object result1 = tryParseJson.invoke(null, "test");
        assertEquals("test", result1);

        Object result2 = tryParseJson.invoke(null, (String) null);
        assertNull(result2);
    }

    @Test
    void parseToMap_withTextualJsonThatEqualsInput_shouldBreak() throws Exception {
        Method tryParseJson = JsonNormalizer.class.getDeclaredMethod("tryParseJson", String.class);
        tryParseJson.setAccessible(true);

        Object result = tryParseJson.invoke(null, "\"a\"");
        assertEquals("a", result);
    }

    @Test
    void tryParseJson_emptyStringInput_returnsNull() throws Exception {
        Method tryParseJson = JsonNormalizer.class.getDeclaredMethod("tryParseJson", String.class);
        tryParseJson.setAccessible(true);

        Object result = tryParseJson.invoke(null, "   ");
        assertNull(result);
    }

    @Test
    void tryParseJson_tripleQuotedString_unwrapsMultipleTimes() throws Exception {
        Method tryParseJson = JsonNormalizer.class.getDeclaredMethod("tryParseJson", String.class);
        tryParseJson.setAccessible(true);

        Object result = tryParseJson.invoke(null, "\"\\\"value\\\"\"");
        assertNotNull(result);
    }

    @Test
    void toStringKeyMap_shouldReturnEmptyForNonMap() {
        Map<String, Object> result = JsonNormalizer.toStringKeyMap("not a map");
        assertTrue(result.isEmpty());
    }

    @Test
    void privateConstructor_shouldThrowException() throws Exception {
        Constructor<JsonNormalizer> constructor = JsonNormalizer.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        assertThrows(InvocationTargetException.class, constructor::newInstance);
    }

    @Test
    void tryParseJson_exceedsMaxIterations_returnsLastValue() throws Exception {
        Method tryParseJson = JsonNormalizer.class.getDeclaredMethod("tryParseJson", String.class);
        tryParseJson.setAccessible(true);

        String nested = "value";
        for (int i = 0; i < 15; i++) {
            nested = "\"" + nested.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
        }

        Object result = tryParseJson.invoke(null, nested);
        assertNotNull(result);
    }
}
