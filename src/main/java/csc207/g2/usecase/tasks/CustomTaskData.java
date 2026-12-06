package csc207.g2.usecase.tasks;

import csc207.g2.entities.CustomTask;

/** A custom task as the use cases report it. {@code dueDate} is YYYY-MM-DD or null. */
public record CustomTaskData(String id,
                             String title,
                             String notes,
                             String dueDate,
                             Integer courseId,
                             boolean completed,
                             String parentTaskTitle) {

    public CustomTaskData(String id, String title, String notes, String dueDate, Integer courseId, boolean completed) {
        this(id, title, notes, dueDate, courseId, completed, null);
    }

    public static CustomTaskData of(CustomTask task) {
        return new CustomTaskData(task.getId(), task.getTitle(), task.getNotes(), task.getDueDate(),
                task.getCourseId(), task.isCompleted(), task.getParentTaskTitle());
    }
}
