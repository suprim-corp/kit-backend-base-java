package dev.suprim.kit.json;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonDateTimeTest {

    @Test
    void fromJson_shouldParseIsoLocalDateTime() {
        String json = "{\"timestamp\":\"2024-01-15T10:30:00\"}";
        Map<?, ?> result = JsonUtils.fromJson(json, Map.class);
        assertNotNull(result.get("timestamp"));
    }

    @Test
    void fromJson_shouldParseIsoOffsetDateTime() {
        String json = "{\"timestamp\":\"2024-01-15T10:30:00+07:00\"}";
        Map<?, ?> result = JsonUtils.fromJson(json, Map.class);
        assertNotNull(result.get("timestamp"));
    }

    record TimestampRecord(LocalDateTime timestamp) {}

    @Test
    void fromJson_shouldParseOffsetDateTimeToLocalDateTime() {
        String json = "{\"timestamp\":\"2024-01-15T10:30:00+07:00\"}";
        TimestampRecord result = JsonUtils.fromJson(json, TimestampRecord.class);
        assertNotNull(result.timestamp());
        assertEquals(10, result.timestamp().getHour());
        assertEquals(30, result.timestamp().getMinute());
    }

    @Test
    void fromJson_shouldParseLocalDateTimeDirectly() {
        String json = "{\"timestamp\":\"2024-01-15T10:30:00\"}";
        TimestampRecord result = JsonUtils.fromJson(json, TimestampRecord.class);
        assertNotNull(result.timestamp());
        assertEquals(2024, result.timestamp().getYear());
        assertEquals(1, result.timestamp().getMonthValue());
        assertEquals(15, result.timestamp().getDayOfMonth());
    }

    @Test
    void fromJson_shouldHandleNullTimestamp() {
        String json = "{\"timestamp\":null}";
        TimestampRecord result = JsonUtils.fromJson(json, TimestampRecord.class);
        assertNull(result.timestamp());
    }

    @Test
    void fromJson_shouldThrowForInvalidDateFormat() {
        String json = "{\"timestamp\":\"not-a-date\"}";
        assertThrows(RuntimeException.class, () -> JsonUtils.fromJson(json, TimestampRecord.class));
    }

    @Test
    void fromJson_shouldHandleEmptyTimestamp() {
        String json = "{\"timestamp\":\"\"}";
        TimestampRecord result = JsonUtils.fromJson(json, TimestampRecord.class);
        assertNull(result.timestamp());
    }

    @Test
    void fromJson_shouldParseIsoOffsetDateTimeWithZ() {
        String json = "{\"timestamp\":\"2024-01-15T10:30:00Z\"}";
        TimestampRecord result = JsonUtils.fromJson(json, TimestampRecord.class);
        assertNotNull(result.timestamp());
    }
}
