package csc207.g2.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Assignment {

    private int id;
    private String name;
    private String description;
    private float points;
    private String dueDate;
    private String htmlUrl;
    private int courseId;
    private float groupWeight;
    private SubmissionState submissionState;
    /** When the student handed it in (ISO-8601 UTC), or null if they never did. */
    private String submittedAt;
    /** The grade recorded on Canvas (e.g. "95", "A", "complete"), or null if ungraded. */
    private String grade;

    public boolean isSubmitted() {
        if (submissionState == null) {
            return false;
        }
        return switch (submissionState) {
            case SUBMITTED, PENDING_REVIEW -> true;
            // Canvas also marks work "graded" when an instructor enters a mark with nothing handed in
            // (a zero for missing work, an excusal, an on-paper test), so only count it with a hand-in time.
            case GRADED -> submittedAt != null;
            case UNSUBMITTED, DELETED -> false;
        };
    }

    /** Whether Canvas has recorded a grade for this assignment, even without an online submission. */
    public boolean isGraded() {
        return submissionState == SubmissionState.GRADED
                || (grade != null && !grade.isBlank());
    }
}
