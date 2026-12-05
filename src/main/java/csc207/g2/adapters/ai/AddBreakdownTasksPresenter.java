package csc207.g2.adapters.ai;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.tasks.CustomTaskRows;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.usecase.ai.AddBreakdownTasksOutputBoundary;
import csc207.g2.usecase.ai.AddBreakdownTasksOutputData;
import csc207.g2.usecase.tasks.CustomTaskData;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** Adds newly saved AI subtasks to {@link DashboardViewModel} and announces success in {@link AiBreakdownViewModel}. */
@RequiredArgsConstructor
public class AddBreakdownTasksPresenter implements AddBreakdownTasksOutputBoundary {

    private final AiBreakdownViewModel breakdownViewModel;
    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(AddBreakdownTasksOutputData outputData) {
        List<TaskRowData> rows = new ArrayList<>(dashboardViewModel.getTaskRows());
        for (CustomTaskData addedTask : outputData.addedTasks()) {
            rows.add(CustomTaskRows.toRow(addedTask, dashboardViewModel.getCourseIds()));
        }
        dashboardViewModel.setTaskRows(rows);

        int count = outputData.addedTasks().size();
        String notice = count == 1
                ? "Added 1 subtask as a custom task."
                : "Added " + count + " subtasks as custom tasks.";
        breakdownViewModel.update(breakdownViewModel.getState().withSavedNotice(notice));
    }

    @Override
    public void prepareFailView(String errorMessage) {
        // Keep the generated breakdown on screen so the student can retry the save without a new AI call.
        breakdownViewModel.update(breakdownViewModel.getState().withSaveError(errorMessage));
    }
}
