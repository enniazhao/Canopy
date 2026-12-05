package csc207.g2.adapters.tasks;

import java.time.LocalDateTime;

/** What the task detail pane displays for a Canvas assignment or a custom task. */
public record TaskDetailData(String id,
                             boolean isCanvasAssignment,
                             String title,
                             String courseCode,
                             LocalDateTime dueAt,
                             Double pointsPossible,
                             double weightPercent,
                             boolean submitted,
                             boolean graded,
                             boolean completed,
                             String descriptionOrNotes,
                             String htmlUrl,
                             boolean customDate,
                             LocalDateTime originalDueAt,
                             boolean reopened) {

    /** A task whose due date is the original one. */
    public TaskDetailData(String id, boolean isCanvasAssignment, String title, String courseCode,
                          LocalDateTime dueAt, Double pointsPossible, double weightPercent, boolean submitted,
                          boolean graded, boolean completed, String descriptionOrNotes, String htmlUrl) {
        this(id, isCanvasAssignment, title, courseCode, dueAt, pointsPossible, weightPercent, submitted,
                graded, completed, descriptionOrNotes, htmlUrl, false, null, false);
    }

    public static TaskDetailData from(TaskRowData row) {
        return new TaskDetailData(
                row.id(), row.canvasAssignment(), row.title(), row.courseCode(), row.dueAt(),
                row.pointsPossible(), row.weightPercent(), row.submitted(), row.graded(), row.completed(),
                row.description(), row.htmlUrl(), row.customDate(), row.originalDueAt(), row.reopened());
    }
}