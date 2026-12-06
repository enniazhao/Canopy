package csc207.g2.adapters.tasks;

import java.time.LocalDateTime;

/**
 * Display model for a single task row in the dashboard.
 *
 * @param dueAt         the due date everything uses: the student's own date when they set one, otherwise the original
 * @param customDate    whether {@code dueAt} is a date the student set
 * @param originalDueAt for a Canvas task with a custom date, the date Canvas gave it (null if Canvas gave none)
 */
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
                          String htmlUrl,
                          boolean customDate,
                          LocalDateTime originalDueAt,
                          boolean reopened,
                          String parentTaskTitle) {

    /** A task with no parent task. */
    public TaskRowData(String id, String title, String courseCode, LocalDateTime dueAt, double weightPercent,
                       boolean completed, boolean submitted, boolean graded, boolean canvasAssignment,
                       String description, Double pointsPossible, String htmlUrl, boolean customDate,
                       LocalDateTime originalDueAt, boolean reopened) {
        this(id, title, courseCode, dueAt, weightPercent, completed, submitted, graded, canvasAssignment,
                description, pointsPossible, htmlUrl, customDate, originalDueAt, reopened, null);
    }

    /** A task whose due date is the original one. */
    public TaskRowData(String id, String title, String courseCode, LocalDateTime dueAt, double weightPercent,
                       boolean completed, boolean submitted, boolean graded, boolean canvasAssignment,
                       String description, Double pointsPossible, String htmlUrl) {
        this(id, title, courseCode, dueAt, weightPercent, completed, submitted, graded, canvasAssignment,
                description, pointsPossible, htmlUrl, false, null, false, null);
    }

    /** Whether this task was created as a subtask of another task. */
    public boolean hasParentTask() {
        return parentTaskTitle != null && !parentTaskTitle.isBlank();
    }

    /** Whether the task is already finished (checked off, submitted, or graded). */
    public boolean isDone() {
        return !reopened && (completed || submitted || graded);
    }

    public TaskRowData withCompletion(boolean newCompleted, boolean newReopened) {
        return new TaskRowData(id, title, courseCode, dueAt, weightPercent, newCompleted, submitted, graded,
                canvasAssignment, description, pointsPossible, htmlUrl, customDate, originalDueAt, newReopened,
                parentTaskTitle);
    }

    /**
     * Gives a Canvas task the student's own due date (everything then uses it), remembering the Canvas date.
     * A null date puts the Canvas date back.
     */
    public TaskRowData withCustomDueDate(LocalDateTime custom, LocalDateTime canvasDueAt) {
        return new TaskRowData(id, title, courseCode, custom != null ? custom : canvasDueAt, weightPercent,
                completed, submitted, graded, canvasAssignment, description, pointsPossible, htmlUrl,
                custom != null, canvasDueAt, reopened, parentTaskTitle);
    }

    /** A personal task's own date changed. It has no separate original. */
    public TaskRowData withPersonalDueDate(LocalDateTime date) {
        return new TaskRowData(id, title, courseCode, date, weightPercent, completed, submitted, graded,
                canvasAssignment, description, pointsPossible, htmlUrl, false, null, reopened, parentTaskTitle);
    }
}