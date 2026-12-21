package dev.suprim.kit.json;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.PropertyNamingStrategy;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

final class JsonNamingMappers {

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

    private JsonNamingMappers() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    static ObjectMapper forStrategy(PropertyNamingStrategy namingStrategy) {
        PropertyNamingStrategy strategy = Optional.ofNullable(namingStrategy)
            .orElse(PropertyNamingStrategies.SNAKE_CASE);
        if (!BUILTIN_NAMING_STRATEGIES.contains(strategy)) {
            return createNamingMapper(strategy);
        }
        return NAMING_MAPPERS.computeIfAbsent(strategy, JsonNamingMappers::createNamingMapper);
    }

    private static ObjectMapper createNamingMapper(PropertyNamingStrategy strategy) {
        return JsonMapper.builderWithJackson2Defaults()
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
            .propertyNamingStrategy(strategy)
            .build();
    }
}
