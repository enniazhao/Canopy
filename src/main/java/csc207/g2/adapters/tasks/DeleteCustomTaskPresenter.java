package csc207.g2.adapters.tasks;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.tasks.DeleteCustomTaskOutputBoundary;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteCustomTaskPresenter implements DeleteCustomTaskOutputBoundary {

    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(String deletedTaskId) {
        dashboardViewModel.setTaskRows(dashboardViewModel.getTaskRows().stream()
                .filter(row -> !row.id().equals(deletedTaskId))
                .toList());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        dashboardViewModel.setErrorMessage(errorMessage);
    }
}
