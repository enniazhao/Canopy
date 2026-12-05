package csc207.g2.usecase.sync;

import java.time.LocalDateTime;

/**
 * Plain assignment summary passed from the sync use cases to the presenter.
 *
 * @param dueAt       Canvas's UTC timestamp, or null
 * @param customDueAt the student's own due date, or null when they haven't set one
 */
public record SyncedAssignment(int id,
                               String title,
                               String dueAt,
                               String description,
                               double pointsPossible,
                               String htmlUrl,
                               boolean submitted,
                               boolean graded,
                               boolean completed,
                               LocalDateTime customDueAt,
                               boolean reopened) {

    /** An assignment the student hasn't given their own due date. */
    public SyncedAssignment(int id, String title, String dueAt, String description, double pointsPossible,
                            String htmlUrl, boolean submitted, boolean graded, boolean completed) {
        this(id, title, dueAt, description, pointsPossible, htmlUrl, submitted, graded, completed, null, false);
    }

    public SyncedAssignment(int id, String title, String dueAt, String description, double pointsPossible,
                            String htmlUrl, boolean submitted, boolean graded, boolean completed,
                            LocalDateTime customDueAt) {
        this(id, title, dueAt, description, pointsPossible, htmlUrl, submitted, graded, completed, customDueAt, false);
    }
}
