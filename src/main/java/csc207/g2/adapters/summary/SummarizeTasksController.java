package csc207.g2.adapters.summary;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.summary.CourseGroups;
import csc207.g2.usecase.summary.SummarizeTasksInputBoundary;
import csc207.g2.usecase.summary.SummarizeTasksInputData;
import csc207.g2.usecase.summary.TaskSnapshot;
import lombok.RequiredArgsConstructor;
import java.util.function.Predicate;

@RequiredArgsConstructor
public class SummarizeTasksController {

    private final SummarizeTasksInputBoundary interactor;
    private final DashboardViewModel dashboardViewModel;
    private Predicate<String> hiddenCourse = code -> false;

    /** Courses whose tasks and summary are left out of the counts (archived courses). */
    public void setHiddenCourse(Predicate<String> hiddenCourse) {
        this.hiddenCourse = hiddenCourse;
    }

    public void execute() {
        interactor.execute(new SummarizeTasksInputData(
                dashboardViewModel.getTaskRows().stream()
                        .filter(row -> row.courseCode() == null || !hiddenCourse.test(row.courseCode()))
                        .map(row -> new TaskSnapshot(row.id(), row.canvasAssignment(), row.completed(),
                                row.submitted(), row.graded(), row.dueAt(), row.reopened()))
                        .toList(),
                dashboardViewModel.getCourseOutlines().stream()
                        .filter(course -> !hiddenCourse.test(course.code()))
                        .map(course -> new CourseGroups(course.code(), course.title(), course.groups().stream()
                                .map(group -> new CourseGroups.Group(
                                        group.name(), group.weightPercent(), group.taskIds()))
                                .toList()))
                        .toList(),
                dashboardViewModel.getOverdueCutoff().getLimit()));
    }
}
