package dev.suprim.kit.json;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

/**
 * Normalizes nested JSON strings and maps inside arbitrary objects.
 */
final class JsonNormalizer {

    private JsonNormalizer() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    static Object normalizeJsonStrings(Object node) {
        // Handle PostgreSQL PGobject via reflection to avoid compile-time dependency
        if (nonNull(node) && "org.postgresql.util.PGobject".equals(node.getClass().getName())) {
            try {
                Method getValue = node.getClass().getMethod("getValue");
                String value = (String) getValue.invoke(node);
                return tryParseJson(value);
            } catch (ReflectiveOperationException | RuntimeException e) {
                return node;
            }
        }

        if (node instanceof Map<?, ?> m) {
            Map<Object, Object> out = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : m.entrySet()) {
                out.put(e.getKey(), normalizeJsonStrings(e.getValue()));
            }
            return out;
        }

        if (node instanceof List<?> list) {
            List<Object> out = new ArrayList<>(list.size());
            for (Object v : list) {
                out.add(normalizeJsonStrings(v));
            }
            return out;
        }

        if (node instanceof String s) {
            Object parsed = tryParseJson(s);
            if (parsed instanceof String) {
                return s;
            }
            return normalizeJsonStrings(parsed);
        }

        return node;
    }

    static Object tryParseJson(String s) {
        if (isNull(s)) {
            return null;
        }

        String cur = s.trim();
        // Bounded loop to prevent infinite recursion with deeply nested JSON strings
        for (int i = 0; i < 10; i++) {
            try {
                ObjectMapper mapper = JsonUtils.getObjectMapper();
                JsonNode node = mapper.readTree(cur);
                if (node.isTextual()) {
                    String inner = node.textValue();
                    cur = inner.trim();
                    continue;
                }
                return mapper.convertValue(node, Object.class);
            } catch (RuntimeException ignore) {
                return cur;
            }
        }
        return cur;
    }

    static Map<String, Object> toStringKeyMap(Object obj) {
        if (!(obj instanceof Map<?, ?> rawMap)) {
            return Map.of();
        }
        return toStringKeyMap(rawMap);
    }

    static Map<String, Object> toStringKeyMap(Map<?, ?> rawMap) {
        Map<String, Object> result = new HashMap<>();
        rawMap.forEach((k, v) -> result.put(String.valueOf(k), v));
        return result;
    }
}
