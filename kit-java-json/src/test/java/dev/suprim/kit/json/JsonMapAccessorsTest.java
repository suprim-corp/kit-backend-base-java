package dev.suprim.kit.json;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonMapAccessorsTest {

    // getListFromMap tests
    @Test
    void getListFromMap_shouldReturnList() {
        Map<String, Object> map = Map.of("items", List.of("a", "b", "c"));
        List<?> result = JsonUtils.getListFromMap(map, "items");
        assertEquals(3, result.size());
    }

    @Test
    void getListFromMap_shouldReturnEmptyForMissingKey() {
        Map<String, Object> map = Map.of("other", "value");
        List<?> result = JsonUtils.getListFromMap(map, "items");
        assertTrue(result.isEmpty());
    }

    @Test
    void getListFromMap_shouldReturnEmptyForNonList() {
        Map<String, Object> map = Map.of("items", "not a list");
        List<?> result = JsonUtils.getListFromMap(map, "items");
        assertTrue(result.isEmpty());
    }

    @Test
    void getListFromMap_shouldReturnEmptyForNullValue() {
        Map<String, Object> map = new HashMap<>();
        map.put("items", null);
        List<?> result = JsonUtils.getListFromMap(map, "items");
        assertTrue(result.isEmpty());
    }

    @Test
    void getListFromMap_withDefault_shouldReturnDefault() {
        Map<String, Object> map = Map.of("other", "value");
        List<String> defaultList = List.of("default");
        List<?> result = JsonUtils.getListFromMap(map, "items", defaultList);
        assertEquals(defaultList, result);
    }

    @Test
    void getListFromMap_withDefault_shouldReturnListWhenExists() {
        Map<String, Object> map = Map.of("items", List.of("a", "b"));
        List<String> defaultList = List.of("default");
        List<?> result = JsonUtils.getListFromMap(map, "items", defaultList);
        assertEquals(2, result.size());
    }

    @Test
    void getListFromMap_withDefault_shouldReturnDefaultForNullValue() {
        Map<String, Object> map = new HashMap<>();
        map.put("items", null);
        List<String> defaultList = List.of("default");
        List<?> result = JsonUtils.getListFromMap(map, "items", defaultList);
        assertEquals(defaultList, result);
    }

    // getMapFromMap tests
    @Test
    void getMapFromMap_shouldReturnNestedMap() {
        Map<String, Object> nested = new HashMap<>();
        nested.put("nested_key", "nested_value");
        Map<String, Object> map = new HashMap<>();
        map.put("nested", nested);

        Map<String, Object> result = JsonUtils.getMapFromMap(map, "nested");
        assertEquals("nested_value", result.get("nested_key"));
    }

    @Test
    void getMapFromMap_shouldReturnEmptyForMissingKey() {
        Map<String, Object> map = Map.of("other", "value");
        Map<String, Object> result = JsonUtils.getMapFromMap(map, "nested");
        assertTrue(result.isEmpty());
    }

    @Test
    void getMapFromMap_shouldReturnEmptyForNonMap() {
        Map<String, Object> map = Map.of("nested", "not a map");
        Map<String, Object> result = JsonUtils.getMapFromMap(map, "nested");
        assertTrue(result.isEmpty());
    }

    @Test
    void getMapFromMap_shouldReturnEmptyForNullValue() {
        Map<String, Object> map = new HashMap<>();
        map.put("nested", null);
        Map<String, Object> result = JsonUtils.getMapFromMap(map, "nested");
        assertTrue(result.isEmpty());
    }

    @Test
    void getMapFromMap_withDefault_shouldReturnDefault() {
        Map<String, Object> map = Map.of("other", "value");
        Map<String, Object> defaultMap = Map.of("default", "value");
        Map<String, Object> result = JsonUtils.getMapFromMap(map, "nested", defaultMap);
        assertEquals(defaultMap, result);
    }

    @Test
    void getMapFromMap_withDefault_shouldReturnMapWhenExists() {
        Map<String, Object> nested = Map.of("key", "value");
        Map<String, Object> map = new HashMap<>();
        map.put("nested", nested);
        Map<String, Object> defaultMap = Map.of("default", "value");
        Map<String, Object> result = JsonUtils.getMapFromMap(map, "nested", defaultMap);
        assertEquals("value", result.get("key"));
    }

    @Test
    void getMapFromMap_withDefault_shouldReturnDefaultForNullValue() {
        Map<String, Object> map = new HashMap<>();
        map.put("nested", null);
        Map<String, Object> defaultMap = Map.of("default", "value");
        Map<String, Object> result = JsonUtils.getMapFromMap(map, "nested", defaultMap);
        assertEquals(defaultMap, result);
    }

    // toStringList tests
    @Test
    void toStringList_shouldConvertList() {
        List<String> result = JsonUtils.toStringList(List.of(1, 2, 3));
        assertEquals(List.of("1", "2", "3"), result);
    }

    @Test
    void toStringList_shouldReturnEmptyForNonList() {
        List<String> result = JsonUtils.toStringList("not a list");
        assertTrue(result.isEmpty());
    }

    @Test
    void toStringList_shouldReturnEmptyForNull() {
        List<String> result = JsonUtils.toStringList(null);
        assertTrue(result.isEmpty());
    }

    // toStringKeyMap tests
    @Test
    void toStringKeyMap_shouldConvertKeys() {
        Map<Integer, String> source = Map.of(1, "one", 2, "two");
        Map<String, Object> result = JsonUtils.toStringKeyMap(source);
        assertEquals("one", result.get("1"));
        assertEquals("two", result.get("2"));
    }

    @Test
    void toStringKeyMap_shouldReturnEmptyForNonMap() {
        Map<String, Object> result = JsonUtils.toStringKeyMap("not a map");
        assertTrue(result.isEmpty());
    }

    @Test
    void toStringKeyMap_shouldReturnEmptyForNull() {
        Map<String, Object> result = JsonUtils.toStringKeyMap(null);
        assertTrue(result.isEmpty());
    }

    // mutableMap tests
    @Test
    void mutableMap_shouldAllowNullKeyAndValue() {
        Map<String, Object> map = JsonUtils.mutableMap(null, null);

        assertTrue(map.containsKey(null));
        assertNull(map.get(null));
    }

    @Test
    void mutableMap_shouldCreateMutableMap() {
        Map<String, Object> map = JsonUtils.mutableMap("key", "value");
        assertDoesNotThrow(() -> map.put("another", "entry"));
        assertEquals(2, map.size());
    }
}
