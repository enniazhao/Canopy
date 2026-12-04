package csc207.g2.usecase.summary;

import java.time.LocalDateTime;

/** The facts about one task that the summary depends on. */
public record TaskSnapshot(String id,
                           boolean canvasAssignment,
                           boolean completed,
                           boolean submitted,
                           boolean graded,
                           LocalDateTime dueAt,
                           boolean reopened) {
    public TaskSnapshot(String id, boolean canvasAssignment, boolean completed, boolean submitted, boolean graded,
                        LocalDateTime dueAt) {
        this(id, canvasAssignment, completed, submitted, graded, dueAt, false);
    }

    public boolean isDone() {
        return !reopened && (completed || submitted || graded);
    }
}
