package csc207.g2.entities;

/**
 * One actionable study step produced by the AI study assistant, together with an effort estimate in minutes.
 */
public record StudySubtask(String title, String notes, int estimatedMinutes) {

    public StudySubtask {
        title = title == null ? "" : title.strip();
        notes = notes == null ? "" : notes.strip();
        estimatedMinutes = Math.max(0, estimatedMinutes);
    }
}
