package csc207.g2.adapters.tasks;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.tasks.SetCustomDueDateOutputBoundary;
import csc207.g2.usecase.tasks.SetCustomDueDateOutputData;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@RequiredArgsConstructor
public class SetCustomDueDatePresenter implements SetCustomDueDateOutputBoundary {

    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(SetCustomDueDateOutputData outputData) {
        dashboardViewModel.setTaskRows(dashboardViewModel.getTaskRows().stream()
                .map(row -> row.id().equals(outputData.taskId()) ? withDate(row, outputData.customDueAt()) : row)
                .toList());
    }

    /** A Canvas task keeps its Canvas date beside the student's. A personal task has only the date it was given. */
    private static TaskRowData withDate(TaskRowData row, LocalDateTime custom) {
        if (!row.canvasAssignment()) {
            return row.withPersonalDueDate(custom == null ? null : custom.toLocalDate().atTime(23, 59));
        }
        LocalDateTime canvasDate = row.customDate() ? row.originalDueAt() : row.dueAt();
        return row.withCustomDueDate(custom, canvasDate);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        // Redraw, so a control the user changed goes back to what is saved.
        dashboardViewModel.setTaskRows(dashboardViewModel.getTaskRows());
        dashboardViewModel.setErrorMessage(errorMessage);
    }
}