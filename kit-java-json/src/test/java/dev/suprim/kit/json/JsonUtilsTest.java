package dev.suprim.kit.json;

import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilsTest {

    record Wrapped(JsonMapConversionTest.TestRecord inner) {}

    @Test
    void getObjectMapper_shouldReturnSharedInstance() {
        assertNotNull(JsonUtils.getObjectMapper());
        assertSame(JsonUtils.getObjectMapper(), JsonUtils.getObjectMapper());
    }

    // toJsonString tests
    @Test
    void toJsonString_shouldSerializeObject() {
        Map<String, Object> map = Map.of("name", "test", "value", 123);
        String json = JsonUtils.toJsonString(map);
        assertTrue(json.contains("\"name\""));
        assertTrue(json.contains("\"test\""));
    }

    @Test
    void toJsonString_shouldSerializeNull() {
        String json = JsonUtils.toJsonString(null);
        assertEquals("null", json);
    }

    @Test
    void toJsonString_shouldSerializeList() {
        List<String> list = List.of("a", "b", "c");
        String json = JsonUtils.toJsonString(list);
        assertEquals("[\"a\",\"b\",\"c\"]", json);
    }

    @Test
    void toJsonString_shouldThrowForUnserializableObject() {
        Map<String, Object> map = new HashMap<>();
        map.put("key", new Object() {
            @Override
            public String toString() {
                return "custom";
            }
        });
        assertThrows(RuntimeException.class, () -> JsonUtils.toJsonString(map));
    }

    // fromJson tests
    @Test
    void fromJson_shouldDeserializeToClass() {
        String json = "{\"name\":\"test\",\"value\":123}";
        Map<?, ?> result = JsonUtils.fromJson(json, Map.class);
        assertEquals("test", result.get("name"));
        assertEquals(123, result.get("value"));
    }

    @Test
    void fromJson_withTypeReference_shouldDeserialize() {
        String json = "[{\"key\":\"value1\"},{\"key\":\"value2\"}]";
        List<Map<String, Object>> result = JsonUtils.fromJson(json, new TypeReference<>() {});
        assertEquals(2, result.size());
        assertEquals("value1", result.get(0).get("key"));
    }

    @Test
    void fromJson_shouldHandleComplexTypeReference() {
        String json = "{\"items\":[{\"name\":\"test\"}]}";
        Map<String, List<Map<String, String>>> result = JsonUtils.fromJson(json, new TypeReference<>() {});
        assertEquals(1, result.get("items").size());
    }

    @Test
    void fromJson_shouldThrowForInvalidJson() {
        assertThrows(RuntimeException.class, () -> JsonUtils.fromJson("invalid json", Map.class));
    }

    @Test
    void fromJson_withTypeReference_shouldThrowForInvalidJson() {
        assertThrows(RuntimeException.class, () ->
            JsonUtils.fromJson("not valid", new TypeReference<List<String>>() {}));
    }

    // fromList tests
    @Test
    void fromList_shouldConvertListOfMaps() {
        List<Map<String, Object>> source = List.of(
                Map.of("name", "first", "value", 1),
                Map.of("name", "second", "value", 2)
        );
        List<JsonMapConversionTest.TestRecord> result =
                JsonUtils.fromList(source, JsonMapConversionTest.TestRecord.class);
        assertEquals(2, result.size());
        assertEquals("first", result.get(0).name());
        assertEquals("second", result.get(1).name());
    }

    @Test
    void fromList_shouldThrowForInvalidMapping() {
        List<Map<String, Object>> source = List.of(Map.of("invalid_field", "value"));
        assertThrows(RuntimeException.class, () ->
            JsonUtils.fromList(source, JsonMapConversionTest.TestRecord.class));
    }

    @Test
    void fromList_shouldNormalizeJsonStrings() {
        Map<String, Object> map = new HashMap<>();
        map.put("inner", "{\"name\":\"first\",\"value\":1}");
        List<Map<String, Object>> source = List.of(map);

        List<Wrapped> result = JsonUtils.fromList(source, Wrapped.class);

        assertEquals("first", result.get(0).inner().name());
    }

    // parseJsonToMap tests
    @Test
    void parseJsonToMap_shouldParseValidJson() {
        String json = "{\"key\":\"value\",\"num\":42}";
        Map<String, Object> result = JsonUtils.parseJsonToMap(json);
        assertEquals("value", result.get("key"));
        assertEquals(42, result.get("num"));
    }

    @Test
    void parseJsonToMap_shouldReturnEmptyForNull() {
        Map<String, Object> result = JsonUtils.parseJsonToMap(null);
        assertTrue(result.isEmpty());
    }

    @Test
    void parseJsonToMap_shouldReturnEmptyForBlank() {
        Map<String, Object> result = JsonUtils.parseJsonToMap("   ");
        assertTrue(result.isEmpty());
    }

    @Test
    void parseJsonToMap_shouldThrowForInvalidJson() {
        assertThrows(RuntimeException.class, () -> JsonUtils.parseJsonToMap("not valid json"));
    }

    @Test
    void parseJsonToMap_shouldReturnEmptyForJsonNull() {
        assertTrue(JsonUtils.parseJsonToMap("null").isEmpty());
    }

    // parseJsonToStringMap tests
    @Test
    void parseJsonToStringMap_shouldParseToStringValues() {
        String json = "{\"name\":\"test\",\"count\":42,\"active\":true}";
        Map<String, String> result = JsonUtils.parseJsonToStringMap(json);
        assertEquals("test", result.get("name"));
        assertEquals("42", result.get("count"));
        assertEquals("true", result.get("active"));
    }

    @Test
    void parseJsonToStringMap_shouldHandleNullValues() {
        String json = "{\"name\":null}";
        Map<String, String> result = JsonUtils.parseJsonToStringMap(json);
        assertNull(result.get("name"));
    }

    @Test
    void parseJsonToStringMap_shouldThrowForInvalidJson() {
        assertThrows(RuntimeException.class, () -> JsonUtils.parseJsonToStringMap("not valid json"));
    }

    @Test
    void parseJsonToStringMap_shouldReturnEmptyForNullAndBlank() {
        assertTrue(JsonUtils.parseJsonToStringMap(null).isEmpty());
        assertTrue(JsonUtils.parseJsonToStringMap("   ").isEmpty());
        assertTrue(JsonUtils.parseJsonToStringMap("null").isEmpty());
    }

    // Private constructor test via reflection
    @Test
    void privateConstructor_shouldThrowException() throws Exception {
        Constructor<JsonUtils> constructor = JsonUtils.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        assertThrows(InvocationTargetException.class, constructor::newInstance);
    }
}
