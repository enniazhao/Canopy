package csc207.g2.app;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.entities.TaskFilter.Kind;
import csc207.g2.framework.dashboard.CourseSummaryPanel;
import csc207.g2.framework.dashboard.CourseSummaryPanel.CourseCardData;
import csc207.g2.framework.dashboard.CourseSummaryPanel.GroupRow;
import csc207.g2.framework.tasks.TaskListPanel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Populates initial UI preview data while real use cases and data gateways are being built.
 * Safe to delete once real DAO/interactor data is wired up.
 */
final class PreviewDataSeeder {

    private PreviewDataSeeder() {
    }

    static void seed(DashboardViewModel dashboardViewModel,
                     TaskListPanel taskListPanel,
                     CourseSummaryPanel courseSummaryPanel,
                     List<String> courses) {
        if (taskListPanel != null) {
            taskListPanel.setTasks(List.of(
                    new TaskRowData("1", "Lab 5: Clean Architecture UI", "CSC207",
                            LocalDateTime.now().plusHours(6), 5, false, false),
                    new TaskRowData("2", "Problem Set 4", "MAT223",
                            LocalDateTime.now().minusHours(3), 10, false, false),
                    new TaskRowData("3", "Personal Errand", null,
                            LocalDateTime.now().plusDays(1), 0, false, false)
            ));
        }

        if (dashboardViewModel != null) {
            dashboardViewModel.setCoursesAndCounts(
                    courses,
                    Map.of(Kind.TODO, 3, Kind.ALL, 3, Kind.UPCOMING, 2, Kind.OVERDUE, 1, Kind.COMPLETED, 0)
            );
        }

        if (courseSummaryPanel != null) {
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
}