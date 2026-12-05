package csc207.g2.usecase.tasks;

import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import lombok.RequiredArgsConstructor;

/** Checks a task off, or unchecks it, and saves the change. */
@RequiredArgsConstructor
public class ToggleCompletionInteractor implements ToggleCompletionInputBoundary {

    private final ToggleCompletionOutputBoundary presenter;
    private final LocalTaskDataAccessInterface localTaskDataAccess;

    @Override
    public void execute(ToggleCompletionInputData inputData) {
        boolean completed;
        boolean reopened = false;
        try {
            LocalTaskData data = localTaskDataAccess.loadLocalData();
            if (inputData.canvasAssignment()) {
                int assignmentId = Integer.parseInt(inputData.taskId());
                completed = !inputData.reopen() && !data.getCompletedAssignmentIds().contains(assignmentId);
                if (completed) {
                    data.getCompletedAssignmentIds().add(assignmentId);
                    data.getReopenedAssignmentIds().remove(assignmentId);
                } else {
                    data.getCompletedAssignmentIds().remove(assignmentId);
                    if (inputData.reopen()) {
                        data.getReopenedAssignmentIds().add(assignmentId);
                    }
                    reopened = data.getReopenedAssignmentIds().contains(assignmentId);
                }
            } else {
                CustomTask task = data.getCustomTasks().stream()
                        .filter(candidate -> candidate.getId().equals(inputData.taskId()))
                        .findFirst()
                        .orElse(null);
                if (task == null) {
                    presenter.prepareFailView("That task no longer exists.");
                    return;
                }
                completed = !task.isCompleted();
                task.setCompleted(completed);
            }
            localTaskDataAccess.saveLocalData(data);
        } catch (RuntimeException e) {
            presenter.prepareFailView("Couldn't update the task: " + e.getMessage());
            return;
        }
        presenter.prepareSuccessView(new ToggleCompletionOutputData(inputData.taskId(), completed, reopened));
    }
}
