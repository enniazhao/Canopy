package csc207.g2.app;

import csc207.g2.adapters.coursesummary.CourseCardData;
import csc207.g2.adapters.coursesummary.GroupRow;
import csc207.g2.framework.dashboard.CourseSummaryPanel;

import java.util.List;

/**
 * Preview data for the course summary, which has no use case yet.
 * Safe to delete once it does.
 */
final class PreviewDataSeeder {

    private PreviewDataSeeder() {
    }

    static void seed(CourseSummaryPanel courseSummaryPanel) {
        courseSummaryPanel.setCourses(List.of(
                new CourseCardData("CSC207", "Software Design", 1, 2, List.of(
                        new GroupRow("Weekly Labs", 15, 1),
                        new GroupRow("Team Project", 45, 1)
                )),
                new CourseCardData("MAT223", "Linear Algebra I", 0, 1, List.of(
                        new GroupRow("Problem Sets", 25, 1)
                ))
        ));
    }
}
