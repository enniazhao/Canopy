package csc207.g2.adapters.search;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.usecase.search.SearchTasksOutputBoundary;
import csc207.g2.usecase.search.SearchTasksOutputData;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class SearchTasksPresenter implements SearchTasksOutputBoundary {

    private final TaskListViewModel taskListViewModel;
    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(SearchTasksOutputData outputData) {
        Map<String, TaskRowData> rows = dashboardViewModel.getTaskRows().stream()
                .collect(Collectors.toMap(TaskRowData::id, Function.identity(), (first, second) -> first));
        taskListViewModel.setState(new TaskListState(outputData.query(),
                outputData.taskIds().stream().map(rows::get).toList()));
        taskListViewModel.firePropertyChange();
    }
}
