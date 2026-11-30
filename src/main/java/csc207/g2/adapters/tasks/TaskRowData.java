package csc207.g2.adapters.tasks;

import java.time.LocalDateTime;

public record TaskRowData(String id,
                          String title,
                          String courseCode,
                          LocalDateTime dueAt,
                          double weightPercent,
                          boolean completed,
                          boolean submitted,
                          boolean canvasAssignment,
                          String description,
                          Double pointsPossible,
                          String htmlUrl) {

    public TaskRowData withCompleted(boolean newCompleted) {
        return new TaskRowData(id, title, courseCode, dueAt, weightPercent, newCompleted, submitted, canvasAssignment, description,
                pointsPossible, htmlUrl);
    }
}
