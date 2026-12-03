package csc207.g2.usecase.tasks;

import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import lombok.RequiredArgsConstructor;

/**
 * Lets a student set their own due date for a task, or go back to the original one, and saves the change.
 * A Canvas assignment keeps its date from Canvas; the student's date is stored beside it.
 */
@RequiredArgsConstructor
public class SetCustomDueDateInteractor implements SetCustomDueDateInputBoundary {

    private final SetCustomDueDateOutputBoundary presenter;
    private final LocalTaskDataAccessInterface localTaskDataAccess;

    @Override
    public void execute(SetCustomDueDateInputData inputData) {
        try {
            LocalTaskData data = localTaskDataAccess.loadLocalData();
            if (inputData.canvasAssignment()) {
                if (inputData.dueAt() == null) {
                    data.getCustomDueDates().remove(inputData.taskId());
                } else {
                    data.getCustomDueDates().put(inputData.taskId(), inputData.dueAt());
                }
            } else {
                // A personal task has no other date: its own due date is the one that changes.
                CustomTask task = data.getCustomTasks().stream()
                        .filter(candidate -> candidate.getId().equals(inputData.taskId()))
                        .findFirst()
                        .orElse(null);
                if (task == null) {
                    presenter.prepareFailView("That task no longer exists.");
                    return;
                }
                task.setDueDate(inputData.dueAt() == null ? null : inputData.dueAt().toLocalDate().toString());
            }
            localTaskDataAccess.saveLocalData(data);
        } catch (RuntimeException e) {
            presenter.prepareFailView("Couldn't change the due date: " + e.getMessage());
            return;
        }
        presenter.prepareSuccessView(new SetCustomDueDateOutputData(inputData.taskId(), inputData.dueAt()));
    }
}