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
                             boolean completed,
                             String descriptionOrNotes,
                             String htmlUrl) {

    /** Builds the detail pane contents for the selected list row. */
    public static TaskDetailData from(TaskRowData row) {
        boolean canvas = row.canvasAssignment();
        // TODO: points, description and link are placeholders until rows carry the real values.
        return new TaskDetailData(
                row.id(),
                canvas,
                row.title(),
                row.courseCode(),
                row.dueAt(),
                canvas ? 100.0 : null,
                row.weightPercent(),
                row.submitted(),
                row.completed(),
                canvas
                        ? "<p>Complete the implementation and push your changes before the deadline.</p>"
                        : "Personal task item.",
                canvas ? "https://q.utoronto.ca" : null);
    }

    public TaskDetailData withCompleted(boolean newCompleted) {
        return new TaskDetailData(id, isCanvasAssignment, title, courseCode, dueAt,
                pointsPossible, weightPercent, submitted, newCompleted, descriptionOrNotes, htmlUrl);
    }
}
