package csc207.g2.usecase.ai;

import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.tasks.CustomTaskData;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Persists a batch of selected AI study subtasks as local {@link CustomTask} items in a single write.
 */
@RequiredArgsConstructor
public class AddBreakdownTasksInteractor implements AddBreakdownTasksInputBoundary {

    private final AddBreakdownTasksOutputBoundary presenter;
    private final LocalTaskDataAccessInterface localTaskDataAccess;

    @Override
    public void execute(AddBreakdownTasksInputData inputData) {
        if (inputData == null || inputData.subtasks().isEmpty()) {
            presenter.prepareFailView("Select at least one subtask to add.");
            return;
        }

        String normalizedDueDate = normalizeDueDate(inputData.dueDate());
        String parentTaskTitle = normalizeText(inputData.parentTaskTitle());
        List<CustomTask> newTasks = new ArrayList<>();
        for (SuggestedSubtaskData subtask : inputData.subtasks()) {
            if (subtask == null || subtask.title() == null || subtask.title().isBlank()) {
                continue;
            }
            String title = subtask.title().strip();
            String notes = formatNotes(subtask);
            newTasks.add(new CustomTask(
                    UUID.randomUUID().toString(),
                    title,
                    notes,
                    normalizedDueDate,
                    inputData.courseId(),
                    false,
                    parentTaskTitle));
        }

        if (newTasks.isEmpty()) {
            presenter.prepareFailView("Select at least one subtask with a title.");
            return;
        }

        try {
            LocalTaskData data = localTaskDataAccess.loadLocalData();
            data.getCustomTasks().addAll(newTasks);
            localTaskDataAccess.saveLocalData(data);
        } catch (RuntimeException e) {
            presenter.prepareFailView("Couldn't save subtasks: " + e.getMessage());
            return;
        }

        List<CustomTaskData> output = newTasks.stream().map(CustomTaskData::of).toList();
        presenter.prepareSuccessView(new AddBreakdownTasksOutputData(output));
    }

    private static String normalizeText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }

    private static String normalizeDueDate(String rawDueDate) {
        if (rawDueDate == null || rawDueDate.isBlank()) {
            return null;
        }
        String trimmed = rawDueDate.strip();
        String datePart = trimmed.length() >= 10 ? trimmed.substring(0, 10) : trimmed;
        try {
            return LocalDate.parse(datePart).toString();
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private static String formatNotes(SuggestedSubtaskData subtask) {
        String notes = subtask.notes() == null ? "" : subtask.notes().strip();
        if (subtask.estimatedMinutes() <= 0) {
            return notes;
        }
        String estimatePrefix = "Estimated effort: " + formatEffort(subtask.estimatedMinutes());
        return notes.isEmpty() ? estimatePrefix : estimatePrefix + "\n" + notes;
    }

    private static String formatEffort(int minutes) {
        if (minutes < 60) {
            return minutes + " min";
        }
        int hours = minutes / 60;
        int remaining = minutes % 60;
        return remaining == 0 ? hours + "h" : hours + "h " + remaining + "m";
    }
}
