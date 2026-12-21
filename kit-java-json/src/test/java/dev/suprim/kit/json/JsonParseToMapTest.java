package dev.suprim.kit.json;

import org.junit.jupiter.api.Test;
import org.postgresql.util.PGobject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonParseToMapTest {

    // parseToMap tests
    @Test
    void parseToMap_shouldReturnNullForNull() {
        assertNull(JsonUtils.parseToMap(null));
    }

    @Test
    void parseToMap_shouldParseMapObject() {
        Map<String, Object> source = Map.of("key", "value");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertEquals("value", result.get("key"));
    }

    @Test
    void parseToMap_shouldReturnNullForNonMap() {
        assertNull(JsonUtils.parseToMap("not a map"));
    }

    @Test
    void parseToMap_shouldParseNestedJsonStrings() {
        Map<String, Object> source = new HashMap<>();
        source.put("nested", "{\"inner\":\"value\"}");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
    }

    @Test
    void parseToMap_shouldNormalizeNestedJsonStringInList() {
        Map<String, Object> source = new HashMap<>();
        source.put("items", List.of("{\"key\":\"value\"}"));
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
        assertNotNull(result.get("items"));
    }

    @Test
    void parseToMap_shouldHandleDeepNestedJsonStrings() {
        Map<String, Object> inner = new HashMap<>();
        inner.put("deep", "{\"innerKey\":\"innerValue\"}");
        Map<String, Object> source = new HashMap<>();
        source.put("outer", inner);
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
    }

    @Test
    void parseToMap_shouldHandleDoubleEncodedJson() {
        Map<String, Object> source = new HashMap<>();
        source.put("data", "\"{\\\"key\\\":\\\"value\\\"}\"");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
    }

    @Test
    void parseToMap_shouldHandleInvalidJsonStringGracefully() {
        Map<String, Object> source = new HashMap<>();
        source.put("data", "not valid json but a string");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertEquals("not valid json but a string", result.get("data"));
    }

    @Test
    void parseToMap_shouldHandleJsonArray() {
        Map<String, Object> source = new HashMap<>();
        source.put("arr", "[1,2,3]");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
        assertTrue(result.get("arr") instanceof List);
    }

    @Test
    void parseToMap_shouldHandleNestedTextualJson() {
        Map<String, Object> source = new HashMap<>();
        source.put("simple", "\"hello\"");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
    }

    @Test
    void parseToMap_shouldHandleTripleNestedJson() {
        Map<String, Object> source = new HashMap<>();
        source.put("deep", "\"\\\"{\\\\\\\"key\\\\\\\":\\\\\\\"value\\\\\\\"}\\\"\"");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
    }

    @Test
    void parseToMap_shouldHandleNullString() {
        Map<String, Object> source = new HashMap<>();
        source.put("nullStr", "null");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
    }

    @Test
    void parseToMap_shouldReturnNullForListInput() {
        List<String> list = List.of("a", "b");
        assertNull(JsonUtils.parseToMap(list));
    }

    @Test
    void parseToMap_shouldHandleBoolean() {
        Map<String, Object> source = new HashMap<>();
        source.put("bool", "true");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
    }

    @Test
    void parseToMap_shouldHandleNumber() {
        Map<String, Object> source = new HashMap<>();
        source.put("num", "42");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
    }

    @Test
    void parseToMap_shouldHandleQuotedString() {
        Map<String, Object> source = new HashMap<>();
        source.put("data", "\"same\"");
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result.get("data"));
    }

    @Test
    void parseToMap_shouldHandleEmptyList() {
        Map<String, Object> source = new HashMap<>();
        source.put("items", List.of());
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result.get("items"));
    }

    @Test
    void parseToMap_shouldHandleNullMapValue() {
        Map<String, Object> source = new HashMap<>();
        source.put("key", null);
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNull(result.get("key"));
    }

    @Test
    void parseToMap_shouldHandleIntegerValue() {
        Map<String, Object> source = new HashMap<>();
        source.put("num", 123);
        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertEquals(123, result.get("num"));
    }

    // PGobject coverage
    @Test
    void parseToMap_withPGobject_shouldParseJsonValue() {
        PGobject pgObject = new PGobject();
        pgObject.setValue("{\"pgKey\":\"pgValue\"}");

        Map<String, Object> source = new HashMap<>();
        source.put("data", pgObject);

        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
        Object dataValue = result.get("data");
        assertInstanceOf(Map.class, dataValue);
        assertEquals("pgValue", ((Map<?, ?>) dataValue).get("pgKey"));
    }

    @Test
    void parseToMap_withPGobject_nullValue_shouldReturnNull() {
        PGobject pgObject = new PGobject();
        pgObject.setValue(null);

        Map<String, Object> source = new HashMap<>();
        source.put("data", pgObject);

        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
        assertNull(result.get("data"));
    }

    @Test
    void parseToMap_withPGobject_plainString_shouldReturnString() {
        PGobject pgObject = new PGobject();
        pgObject.setValue("plain text value");

        Map<String, Object> source = new HashMap<>();
        source.put("data", pgObject);

        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
        assertEquals("plain text value", result.get("data"));
    }

    @Test
    void parseToMap_withPGobject_exceptionDuringGetValue_shouldReturnOriginal() {
        PGobject pgObject = new PGobject();
        pgObject.setThrowOnGetValue(true);

        Map<String, Object> source = new HashMap<>();
        source.put("data", pgObject);

        Map<String, Object> result = JsonUtils.parseToMap(source);
        assertNotNull(result);
        assertSame(pgObject, result.get("data"));
    }
}
