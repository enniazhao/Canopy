package csc207.g2.adapters.tasks;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.tasks.ToggleCompletionOutputBoundary;
import csc207.g2.usecase.tasks.ToggleCompletionOutputData;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ToggleCompletionPresenter implements ToggleCompletionOutputBoundary {

    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(ToggleCompletionOutputData outputData) {
        dashboardViewModel.setTaskRows(dashboardViewModel.getTaskRows().stream()
                .map(row -> row.id().equals(outputData.taskId())
                        ? row.withCompletion(outputData.completed(), outputData.reopened())
                        : row)
                .toList());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        // Redraw, so a checkbox the user clicked goes back to what is saved.
        dashboardViewModel.setTaskRows(dashboardViewModel.getTaskRows());
        dashboardViewModel.setErrorMessage(errorMessage);
    }
}
