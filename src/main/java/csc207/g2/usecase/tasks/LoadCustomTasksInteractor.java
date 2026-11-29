package csc207.g2.usecase.tasks;

import lombok.RequiredArgsConstructor;

import java.util.List;

/** Reads the saved personal tasks, so they show before any Canvas sync. */
@RequiredArgsConstructor
public class LoadCustomTasksInteractor implements LoadCustomTasksInputBoundary {

    private final LoadCustomTasksOutputBoundary presenter;
    private final LocalTaskDataAccessInterface localTaskDataAccess;

    @Override
    public void execute() {
        List<CustomTaskData> tasks;
        try {
            tasks = localTaskDataAccess.loadLocalData().getCustomTasks().stream()
                    .map(CustomTaskData::of)
                    .toList();
        } catch (RuntimeException e) {
            presenter.prepareFailView("Couldn't load your tasks: " + e.getMessage());
            return;
        }
        presenter.prepareSuccessView(tasks);
    }
}
