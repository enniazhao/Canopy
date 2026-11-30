package csc207.g2.usecase.sync;

/** @param dueAt Canvas's UTC timestamp, or null */
public record SyncedAssignment(int id,
                               String title,
                               String dueAt,
                               String description,
                               double pointsPossible,
                               String htmlUrl,
                               boolean submitted,
                               boolean graded,
                               boolean completed) { }
