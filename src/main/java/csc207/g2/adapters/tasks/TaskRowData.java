package csc207.g2.adapters.tasks;

import java.time.LocalDateTime;

public record TaskRowData(String id,
                          String title,
                          String courseCode,
                          LocalDateTime dueAt,
                          double weightPercent,
                          boolean completed,
                          boolean submitted,
                          boolean graded,
                          boolean canvasAssignment,
                          String description,
                          Double pointsPossible,
                          String htmlUrl) {

    /** Whether the task is already finished (checked off, submitted, or graded). */
    public boolean isDone() {
        return completed || submitted || graded;
    }

    public TaskRowData withCompleted(boolean newCompleted) {
        return new TaskRowData(id, title, courseCode, dueAt, weightPercent, newCompleted, submitted, graded,
                canvasAssignment, description, pointsPossible, htmlUrl);
    }
}
