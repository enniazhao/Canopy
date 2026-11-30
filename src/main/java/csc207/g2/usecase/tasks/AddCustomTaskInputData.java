package csc207.g2.usecase.tasks;

/** The add-task form as entered. {@code dueDate} may be blank and {@code courseId} null. */
public record AddCustomTaskInputData(String title, String dueDate, Integer courseId, String notes) { }
