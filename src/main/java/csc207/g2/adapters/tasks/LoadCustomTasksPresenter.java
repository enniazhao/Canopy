package csc207.g2.adapters.tasks;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.tasks.CustomTaskData;
import csc207.g2.usecase.tasks.LoadCustomTasksOutputBoundary;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class LoadCustomTasksPresenter implements LoadCustomTasksOutputBoundary {

    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(List<CustomTaskData> tasks) {
        dashboardViewModel.setTaskRows(tasks.stream()
                .map(task -> CustomTaskRows.toRow(task, dashboardViewModel.getCourseIds()))
                .toList());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        dashboardViewModel.setErrorMessage(errorMessage);
    }
}
