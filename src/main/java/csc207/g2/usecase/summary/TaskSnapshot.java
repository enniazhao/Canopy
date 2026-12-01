package csc207.g2.usecase.summary;

import java.time.LocalDateTime;

/**
 * The facts about one task that the summary depends on.
 *
 * @param courseCode the task's course, or null for a personal task
 */
public record TaskSnapshot(String id,
                           String courseCode,
                           boolean canvasAssignment,
                           boolean completed,
                           boolean submitted,
                           boolean graded,
                           LocalDateTime dueAt) { }
