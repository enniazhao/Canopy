package csc207.g2.adapters.summary;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.summary.CourseGroups;
import csc207.g2.usecase.summary.SummarizeTasksInputBoundary;
import csc207.g2.usecase.summary.SummarizeTasksInputData;
import csc207.g2.usecase.summary.TaskSnapshot;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SummarizeTasksController {

    private final SummarizeTasksInputBoundary interactor;
    private final DashboardViewModel dashboardViewModel;

    /** Summarizes the tasks and courses currently shown. */
    public void execute() {
        interactor.execute(new SummarizeTasksInputData(
                dashboardViewModel.getTaskRows().stream()
                        .map(row -> new TaskSnapshot(row.id(), row.courseCode(), row.canvasAssignment(),
                                row.completed(), row.submitted(), row.graded(), row.dueAt()))
                        .toList(),
                dashboardViewModel.getCourseOutlines().stream()
                        .map(course -> new CourseGroups(course.code(), course.title(), course.groups().stream()
                                .map(group -> new CourseGroups.Group(
                                        group.name(), group.weightPercent(), group.taskIds()))
                                .toList()))
                        .toList(),
                dashboardViewModel.getOverdueCutoff().getLimit(),
                dashboardViewModel.getHiddenCourses()));
    }
}
