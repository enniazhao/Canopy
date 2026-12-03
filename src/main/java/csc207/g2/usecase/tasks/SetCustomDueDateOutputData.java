package csc207.g2.usecase.tasks;

import java.time.LocalDateTime;

/** The date to show after a change: the student's date, or null when the original applies again. */
public record SetCustomDueDateOutputData(String taskId, LocalDateTime customDueAt) { }