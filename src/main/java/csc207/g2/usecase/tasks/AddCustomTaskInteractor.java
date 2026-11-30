package csc207.g2.usecase.tasks;

import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/** Validates a new personal task, gives it a unique id and saves it. */
@RequiredArgsConstructor
public class AddCustomTaskInteractor implements AddCustomTaskInputBoundary {

    private final AddCustomTaskOutputBoundary presenter;
    private final LocalTaskDataAccessInterface localTaskDataAccess;

    @Override
    public void execute(AddCustomTaskInputData inputData) {
        String title = inputData.title() == null ? "" : inputData.title().strip();
        if (title.isEmpty()) {
            presenter.prepareFailView("Title is required.");
            return;
        }
        String dueDate = inputData.dueDate() == null ? "" : inputData.dueDate().strip();
        if (!dueDate.isEmpty()) {
            try {
                dueDate = LocalDate.parse(dueDate).toString();
            } catch (DateTimeParseException e) {
                presenter.prepareFailView("Due date must follow YYYY-MM-DD (e.g., 2026-12-01).");
                return;
            }
        }
        String notes = inputData.notes() == null ? "" : inputData.notes().strip();

        CustomTask task = new CustomTask(UUID.randomUUID().toString(), title, notes,
                dueDate.isEmpty() ? null : dueDate, inputData.courseId(), false);
        try {
            LocalTaskData data = localTaskDataAccess.loadLocalData();
            data.getCustomTasks().add(task);
            localTaskDataAccess.saveLocalData(data);
        } catch (RuntimeException e) {
            presenter.prepareFailView("Couldn't save the task: " + e.getMessage());
            return;
        }
        presenter.prepareSuccessView(CustomTaskData.of(task));
    }
}
