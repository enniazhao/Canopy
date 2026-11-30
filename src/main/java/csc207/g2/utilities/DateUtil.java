package csc207.g2.utilities;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

public class DateUtil {
    /**
     * Canvas sends {@code due_at} as a UTC ISO-8601 timestamp (e.g. "2026-11-30T23:59:00Z"), or null when the
     * assignment has no due date. Converts it to local wall-clock time; returns null for missing or unparseable values.
     */
    public static LocalDateTime toLocalDueDate(String dueAt, ZoneId zone) {
        if (dueAt == null || dueAt.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(dueAt).atZoneSameInstant(zone).toLocalDateTime();
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static long toMillis(String dueAt) {
        return Instant.parse(dueAt).toEpochMilli();
    }
}
