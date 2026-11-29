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

    public TaskDetailData withCompleted(boolean newCompleted) {
        return new TaskDetailData(id, isCanvasAssignment, title, courseCode, dueAt,
                pointsPossible, weightPercent, submitted, newCompleted, descriptionOrNotes, htmlUrl);
    }
}
