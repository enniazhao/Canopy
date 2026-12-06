package csc207.g2.adapters.tasks;

import csc207.g2.usecase.tasks.CustomTaskData;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Map;

/** Turns custom tasks into list rows. */
public final class CustomTaskRows {

    private CustomTaskRows() {
    }

    /**
     * Converts a custom task into a display row.
     *
     * @param courseIds the synced courses, from course code to id
     */
    public static TaskRowData toRow(CustomTaskData task, Map<String, Integer> courseIds) {
        String courseCode = courseIds.entrySet().stream()
                .filter(entry -> entry.getValue().equals(task.courseId()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        return new TaskRowData(task.id(), task.title(), courseCode, endOfDay(task.dueDate()), 0,
                task.completed(), false, false, false, task.notes(), null, null, false, null, false,
                task.parentTaskTitle());
    }

    /** A date-only deadline lasts until the end of that day; missing or unreadable dates give null. */
    private static LocalDateTime endOfDay(String date) {
        if (date == null) {
            return null;
        }
        try {
            return LocalDate.parse(date).atTime(23, 59);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
