package csc207.g2.usecase.search;

import java.time.LocalDateTime;

/** The facts about one task that searching and sorting depend on. */
public record SearchableTask(String id,
                             String title,
                             String courseCode,
                             LocalDateTime dueAt,
                             double weightPercent,
                             boolean completed,
                             boolean submitted,
                             boolean graded) { }
