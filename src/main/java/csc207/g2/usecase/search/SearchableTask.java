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
                             boolean graded,
                             String courseTitle,
                             boolean reopened,
                             boolean canvasAssignment,
                             String parentTaskTitle) {

    public SearchableTask(String id, String title, String courseCode, LocalDateTime dueAt,
                          double weightPercent, boolean completed, boolean submitted, boolean graded,
                          String courseTitle, boolean reopened) {
        this(id, title, courseCode, dueAt, weightPercent, completed, submitted, graded, courseTitle, reopened,
                courseCode != null, null);
    }

    public SearchableTask(String id, String title, String courseCode, LocalDateTime dueAt,
                          double weightPercent, boolean completed, boolean submitted, boolean graded,
                          String courseTitle) {
        this(id, title, courseCode, dueAt, weightPercent, completed, submitted, graded, courseTitle, false);
    }

    /** A task with no known course title (personal tasks, and tests that don't care). */
    public SearchableTask(String id, String title, String courseCode, LocalDateTime dueAt,
                          double weightPercent, boolean completed, boolean submitted, boolean graded) {
        this(id, title, courseCode, dueAt, weightPercent, completed, submitted, graded, null);
    }

    public boolean isDone() {
        return !reopened && (completed || submitted || graded);
    }
}