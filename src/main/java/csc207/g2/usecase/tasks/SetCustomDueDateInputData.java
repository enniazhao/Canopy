package csc207.g2.usecase.tasks;

import java.time.LocalDateTime;

/** The student's own due date for a task; a null date goes back to the original one. */
public record SetCustomDueDateInputData(String taskId, boolean canvasAssignment, LocalDateTime dueAt) { }