package dev.suprim.kit.json;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.PropertyNamingStrategy;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

/**
 * JSON utilities for serialization, deserialization, and map conversions.
 */
public final class JsonUtils {
    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();
    private static final Set<PropertyNamingStrategy> BUILTIN_NAMING_STRATEGIES = Set.of(
            PropertyNamingStrategies.LOWER_CAMEL_CASE,
            PropertyNamingStrategies.UPPER_CAMEL_CASE,
            PropertyNamingStrategies.SNAKE_CASE,
            PropertyNamingStrategies.UPPER_SNAKE_CASE,
            PropertyNamingStrategies.LOWER_CASE,
            PropertyNamingStrategies.KEBAB_CASE,
            PropertyNamingStrategies.LOWER_DOT_CASE
    );
    private static final Map<PropertyNamingStrategy, ObjectMapper> NAMING_MAPPERS =
            new ConcurrentHashMap<>();

    private JsonUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    private static ObjectMapper createObjectMapper() {
        SimpleModule javaTimeModule = new SimpleModule();
        javaTimeModule.addDeserializer(LocalDateTime.class, new ValueDeserializer<>() {
            @Override
            public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
                String dateString = Optional.ofNullable(p.getText())
                    .filter(value -> !value.isEmpty())
                    .orElse(null);
                if (isNull(dateString)) {
                    return null;
                }
                try {
                    OffsetDateTime odt = OffsetDateTime.parse(dateString, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
                    return odt.toLocalDateTime();
                } catch (Exception e1) {
                    try {
                        return LocalDateTime.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    } catch (Exception e2) {
                        throw DatabindException.from(p, "Unable to parse date: " + dateString, e2);
                    }
                }
            }
        });
        return JsonMapper.builderWithJackson2Defaults()
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .addModule(javaTimeModule)
            .build();
    }

    /** Returns the shared ObjectMapper instance. */
    public static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }

    /** Serializes an object to JSON string. */
    public static String toJsonString(Object object) {
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize object to JSON", e);
        }
    }

    /** Deserializes JSON string to object. */
    public static <T> T fromJson(String json, Class<T> valueType) {
        try {
            return OBJECT_MAPPER.readValue(json, valueType);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize JSON to object", e);
        }
    }

    /** Deserializes JSON string to object with TypeReference. */
    public static <T> T fromJson(String json, TypeReference<T> typeRef) {
        try {
            return OBJECT_MAPPER.readValue(json, typeRef);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize JSON to object", e);
        }
    }

    /** Converts an object to Map using snake_case keys. */
    public static Map<String, Object> toMap(Object object) {
        try {
            return OBJECT_MAPPER.convertValue(object, new TypeReference<>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert object to map", e);
        }
    }

    /** Converts an object to Map using specified naming strategy. */
    public static Map<String, Object> toMap(Object object, PropertyNamingStrategy namingStrategy) {
        try {
            return mapperFor(namingStrategy).convertValue(object, new TypeReference<>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert object to map", e);
        }
    }

    private static ObjectMapper mapperFor(PropertyNamingStrategy namingStrategy) {
        PropertyNamingStrategy strategy = Optional.ofNullable(namingStrategy)
            .orElse(PropertyNamingStrategies.SNAKE_CASE);
        if (!BUILTIN_NAMING_STRATEGIES.contains(strategy)) {
            return createNamingMapper(strategy);
        }
        return NAMING_MAPPERS.computeIfAbsent(strategy, JsonUtils::createNamingMapper);
    }

    private static ObjectMapper createNamingMapper(PropertyNamingStrategy strategy) {
        return JsonMapper.builderWithJackson2Defaults()
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
            .propertyNamingStrategy(strategy)
            .build();
    }

    /** Converts a Map to object. */
    public static <T> T fromMap(Map<String, Object> source, Class<T> valueType) {
        try {
            Object normalized = JsonNormalizer.normalizeJsonStrings(source);
            Map<String, Object> normalizedMap = JsonNormalizer.toStringKeyMap(normalized);
            return OBJECT_MAPPER.convertValue(normalizedMap, valueType);
        } catch (Exception e) {
            throw new RuntimeException("Failed to map to " + valueType.getSimpleName(), e);
        }
    }

    /** Converts a List of Maps to List of objects. */
    public static <T> List<T> fromList(List<Map<String, Object>> source, Class<T> valueType) {
        try {
            return source.stream()
                .map(map -> {
                    Object normalized = JsonNormalizer.normalizeJsonStrings(map);
                    Map<String, Object> normalizedMap = JsonNormalizer.toStringKeyMap(normalized);
                    return OBJECT_MAPPER.convertValue(normalizedMap, valueType);
                }
                )
                .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Failed to map list to " + valueType.getSimpleName(), e);
        }
    }

    /** Parses JSON string to Map. */
    public static Map<String, Object> parseJsonToMap(String json) {
        if (isNull(json) || json.isBlank()) {
            return Map.of();
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse JSON string to map: " + e.getMessage(), e);
        }
    }

    /** Parses JSON string to Map with String values. */
    public static Map<String, String> parseJsonToStringMap(String json) {
        if (isNull(json) || json.isBlank()) {
            return Map.of();
        }
        try {
            Map<String, Object> raw = OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
            if (isNull(raw)) {
                return Map.of();
            }
            Map<String, String> result = new HashMap<>();
            raw.forEach((k, v) -> {
                if (isNull(v)) {
                    result.put(k, null);
                } else {
                    result.put(k, String.valueOf(v));
                }
            });
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse JSON to string map", e);
        }
    }

    /** Safely get a List from a map. */
    public static List<?> getListFromMap(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value instanceof List<?> list ? list : List.of();
    }

    /** Safely get a List from a map with default value. */
    public static List<?> getListFromMap(Map<String, Object> map, String key, List<?> defaultValue) {
        Object value = map.get(key);
        return value instanceof List<?> list ? list : defaultValue;
    }

    /** Safely get a Map from a map. */
    public static Map<String, Object> getMapFromMap(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value instanceof Map<?, ?> rawMap ? JsonNormalizer.toStringKeyMap(rawMap) : Map.of();
    }

    /** Safely get a Map from a map with default value. */
    public static Map<String, Object> getMapFromMap(Map<String, Object> map, String key, Map<String, Object> defaultValue) {
        Object value = map.get(key);
        return value instanceof Map<?, ?> rawMap ? JsonNormalizer.toStringKeyMap(rawMap) : defaultValue;
    }

    /** Converts any object to List of Strings. */
    public static List<String> toStringList(Object obj) {
        if (obj instanceof List<?> list) {
            return list.stream().map(String::valueOf).collect(Collectors.toList());
        }
        return List.of();
    }

    /** Converts Map with any keys to Map with String keys. */
    public static Map<String, Object> toStringKeyMap(Object obj) {
        return obj instanceof Map<?, ?> rawMap ? JsonNormalizer.toStringKeyMap(rawMap) : Map.of();
    }

    /** Creates a mutable HashMap from key-value pair. */
    public static Map<String, Object> mutableMap(String key, Object value) {
        return new HashMap<>(Map.of(key, value));
    }

    /** Parses any object (including PGobject) to Map. Returns null if input is null. */
    public static Map<String, Object> parseToMap(Object obj) {
        if (isNull(obj)) {
            return null;
        }
        Object normalized = JsonNormalizer.normalizeJsonStrings(obj);
        if (normalized instanceof Map<?, ?> map) {
            return JsonNormalizer.toStringKeyMap(map);
        }
        return null;
    }
}
