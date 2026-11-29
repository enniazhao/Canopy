package csc207.g2.entities;

import com.google.gson.annotations.SerializedName;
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
    @SerializedName("points_possible")
    private float points;
    @SerializedName("due_at")
    private String dueDate;
    @SerializedName("html_url")
    private String htmlUrl;
    @SerializedName("course_id")
    private int courseId;
    private float groupWeight;
    private SubmissionState submissionState;
    /** When the student handed it in (ISO-8601 UTC), or null if they never did. */
    private String submittedAt;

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
}
