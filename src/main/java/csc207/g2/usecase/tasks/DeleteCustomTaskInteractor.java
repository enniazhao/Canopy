package csc207.g2.usecase.tasks;

import csc207.g2.entities.LocalTaskData;
import lombok.RequiredArgsConstructor;

/** Removes a personal task and saves the change. */
@RequiredArgsConstructor
public class DeleteCustomTaskInteractor implements DeleteCustomTaskInputBoundary {

    private final DeleteCustomTaskOutputBoundary presenter;
    private final LocalTaskDataAccessInterface localTaskDataAccess;

    @Override
    public void execute(DeleteCustomTaskInputData inputData) {
        try {
            LocalTaskData data = localTaskDataAccess.loadLocalData();
            if (!data.getCustomTasks().removeIf(task -> task.getId().equals(inputData.taskId()))) {
                presenter.prepareFailView("That task no longer exists.");
                return;
            }
            localTaskDataAccess.saveLocalData(data);
        } catch (RuntimeException e) {
            presenter.prepareFailView("Couldn't delete the task: " + e.getMessage());
            return;
        }
        presenter.prepareSuccessView(inputData.taskId());
    }
}
