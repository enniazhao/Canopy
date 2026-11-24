package csc207.g2.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Criteria {

    /**
     * Sentinel {@code courseId} value to filter for personal custom tasks only ({@code null} means all courses).
     */
    public static final int PERSONAL_COURSE_ID = -1;

    public enum StatusFilter {
        ALL,
        UPCOMING,
        OVERDUE,
        COMPLETED
    }

    public enum SortOption {
        DUE_DATE,
        WEIGHT,
        NAME
    }

    private Integer courseId;
    private StatusFilter statusFilter = StatusFilter.ALL;
    private String searchQuery = "";
    private SortOption sortOption = SortOption.DUE_DATE;
}
