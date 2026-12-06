package csc207.g2.adapters.search;

import csc207.g2.adapters.coursesummary.CourseOutline;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.usecase.search.SearchTasksInputBoundary;
import csc207.g2.usecase.search.SearchTasksInputData;
import csc207.g2.usecase.search.SearchableTask;
import csc207.g2.usecase.search.TaskView;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class SearchTasksController {

    private final SearchTasksInputBoundary interactor;
    private final DashboardViewModel dashboardViewModel;

    public void execute(String query, SortOption sort, TaskFilter filter) {
        Map<String, String> courseTitles = new HashMap<>();
        for (CourseOutline course : dashboardViewModel.getCourseOutlines()) {
            courseTitles.put(course.code(), course.title());
        }
        interactor.execute(new SearchTasksInputData(query, sort.getSortKey(),
                TaskView.valueOf(filter.kind().name()), filter.courseCode(),
                dashboardViewModel.getTaskRows().stream()
                        .map(row -> new SearchableTask(row.id(), row.title(), row.courseCode(), row.dueAt(),
                                row.weightPercent(), row.completed(), row.submitted(), row.graded(),
                                row.courseCode() == null ? null : courseTitles.get(row.courseCode()),
                                row.reopened(), row.canvasAssignment(), row.parentTaskTitle()))
                        .toList(),
                dashboardViewModel.getOverdueCutoff().getLimit()));
    }
}
