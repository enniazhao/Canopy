package csc207.g2.adapters.tasks;

import csc207.g2.usecase.tasks.SetCustomDueDateInputBoundary;
import csc207.g2.usecase.tasks.SetCustomDueDateInputData;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@RequiredArgsConstructor
public class SetCustomDueDateController {

    private final SetCustomDueDateInputBoundary interactor;

    /** A null date puts the original due date back. */
    public void execute(String taskId, boolean canvasAssignment, LocalDateTime dueAt) {
        interactor.execute(new SetCustomDueDateInputData(taskId, canvasAssignment, dueAt));
    }
}