package csc207.g2.adapters.search;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.search.SearchTasksInputBoundary;
import csc207.g2.usecase.search.SearchTasksInputData;
import csc207.g2.usecase.search.SearchableTask;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SearchTasksController {

    private final SearchTasksInputBoundary interactor;
    private final DashboardViewModel dashboardViewModel;

    public void execute(String query, SortOption sort) {
        interactor.execute(new SearchTasksInputData(query, sort.getSortKey(),
                dashboardViewModel.getTaskRows().stream()
                        .map(row -> new SearchableTask(row.id(), row.title(), row.courseCode(), row.dueAt(),
                                row.weightPercent()))
                        .toList()));
    }
}
