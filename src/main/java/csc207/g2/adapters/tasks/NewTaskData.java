package csc207.g2.adapters.tasks;

import java.time.LocalDate;

/** Values entered in the add-task form. */
public record NewTaskData(String title,
                          LocalDate dueDate,
                          String courseCode,
                          String notes) { }
