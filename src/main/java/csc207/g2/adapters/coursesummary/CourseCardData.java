package csc207.g2.adapters.coursesummary;

import java.util.List;

/** What one course summary card displays. */
public record CourseCardData(String code,
                             String title,
                             int completedCount,
                             int totalCount,
                             List<GroupRow> groups) { }
