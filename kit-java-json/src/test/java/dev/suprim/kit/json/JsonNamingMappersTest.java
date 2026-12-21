package dev.suprim.kit.json;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.PropertyNamingStrategy;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonNamingMappersTest {

    record Sample(String firstName) {}

    @Test
    void customStrategy_buildsMapperWithoutCaching() {
        PropertyNamingStrategy custom = new PropertyNamingStrategy();

        Map<String, Object> result = JsonUtils.toMap(new Sample("John"), custom);

        assertEquals("John", result.get("firstName"));
    }

    @Test
    void privateConstructor_throws() throws Exception {
        Constructor<JsonNamingMappers> constructor =
                JsonNamingMappers.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        InvocationTargetException exception = assertThrows(
                InvocationTargetException.class,
                constructor::newInstance
        );

        assertTrue(exception.getCause() instanceof UnsupportedOperationException);
    }
}
