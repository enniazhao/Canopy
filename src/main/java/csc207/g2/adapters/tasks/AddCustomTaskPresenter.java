package csc207.g2.adapters.tasks;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.tasks.AddCustomTaskOutputBoundary;
import csc207.g2.usecase.tasks.CustomTaskData;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class AddCustomTaskPresenter implements AddCustomTaskOutputBoundary {

    private final AddTaskViewModel addTaskViewModel;
    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(CustomTaskData addedTask) {
        addTaskViewModel.setState(null);
        addTaskViewModel.firePropertyChange();
        List<TaskRowData> rows = new ArrayList<>(dashboardViewModel.getTaskRows());
        rows.add(CustomTaskRows.toRow(addedTask, dashboardViewModel.getCourseIds()));
        dashboardViewModel.setTaskRows(rows);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        addTaskViewModel.setState(errorMessage);
        addTaskViewModel.firePropertyChange();
    }
}
