package csc207.g2.adapters.summary;

import csc207.g2.adapters.coursesummary.CourseCardData;
import csc207.g2.adapters.coursesummary.GroupRow;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.dashboard.TaskFilter.Kind;
import csc207.g2.usecase.summary.SummarizeTasksOutputBoundary;
import csc207.g2.usecase.summary.SummarizeTasksOutputData;
import csc207.g2.usecase.summary.TaskCountsData;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public class SummarizeTasksPresenter implements SummarizeTasksOutputBoundary {

    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(SummarizeTasksOutputData outputData) {
        TaskCountsData counts = outputData.counts();
        dashboardViewModel.setSummary(
                Map.of(Kind.TODO, counts.todo(), Kind.ALL, counts.all(), Kind.UPCOMING, counts.upcoming(),
                        Kind.OVERDUE, counts.overdue(), Kind.COMPLETED, counts.completed()),
                outputData.courses().stream()
                        .map(course -> new CourseCardData(course.code(), course.title(), course.completedCount(),
                                course.totalCount(), course.groups().stream()
                                .map(group -> new GroupRow(group.name(), group.weightPercent(), group.taskCount()))
                                .toList()))
                        .toList());
    }
}
