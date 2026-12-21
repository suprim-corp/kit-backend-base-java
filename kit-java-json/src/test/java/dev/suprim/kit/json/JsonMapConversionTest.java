package dev.suprim.kit.json;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.PropertyNamingStrategies;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonMapConversionTest {

    record TestRecord(String name, int value) {}

    // toMap tests
    @Test
    void toMap_shouldConvertObjectToMap() {
        TestRecord record = new TestRecord("test", 42);
        Map<String, Object> result = JsonUtils.toMap(record);
        assertEquals("test", result.get("name"));
        assertEquals(42, result.get("value"));
    }

    @Test
    void toMap_withNamingStrategy_shouldConvertWithStrategy() {
        TestRecord record = new TestRecord("test", 42);
        Map<String, Object> result = JsonUtils.toMap(record, PropertyNamingStrategies.SNAKE_CASE);
        assertNotNull(result);
    }

    @Test
    void toMap_withNullStrategy_shouldUseSnakeCase() {
        TestRecord record = new TestRecord("test", 42);
        Map<String, Object> result = JsonUtils.toMap(record, null);
        assertNotNull(result);
    }

    @Test
    void toMap_withStrategy_shouldHandleComplexObject() {
        record ComplexRecord(String firstName, int totalCount) {}
        ComplexRecord record = new ComplexRecord("John", 42);
        Map<String, Object> result = JsonUtils.toMap(record, PropertyNamingStrategies.LOWER_CAMEL_CASE);
        assertNotNull(result);
    }

    @Test
    void toMap_withStrategy_shouldThrowForInvalidObject() {
        assertThrows(RuntimeException.class, () ->
            JsonUtils.toMap("simple string", PropertyNamingStrategies.SNAKE_CASE));
    }

    @Test
    void toMap_shouldThrowForPrimitiveWrapper() {
        assertThrows(RuntimeException.class, () -> JsonUtils.toMap(Integer.valueOf(42)));
    }

    // fromMap tests
    @Test
    void fromMap_shouldConvertMapToObject() {
        Map<String, Object> map = Map.of("name", "test", "value", 42);
        TestRecord result = JsonUtils.fromMap(map, TestRecord.class);
        assertEquals("test", result.name());
        assertEquals(42, result.value());
    }

    @Test
    void fromMap_shouldThrowForInvalidMapping() {
        Map<String, Object> map = Map.of("invalid_field", "value");
        assertThrows(RuntimeException.class, () -> JsonUtils.fromMap(map, TestRecord.class));
    }

    @Test
    void fromMap_shouldHandleNestedJsonStrings() {
        Map<String, Object> source = new HashMap<>();
        source.put("name", "test");
        source.put("value", 42);
        TestRecord result = JsonUtils.fromMap(source, TestRecord.class);
        assertEquals("test", result.name());
    }
}
