package csc207.g2.adapters.tasks;

import csc207.g2.usecase.tasks.ToggleCompletionInputBoundary;
import csc207.g2.usecase.tasks.ToggleCompletionInputData;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ToggleCompletionController {

    private final ToggleCompletionInputBoundary interactor;

    public void execute(String taskId, boolean canvasAssignment) {
        interactor.execute(new ToggleCompletionInputData(taskId, canvasAssignment));
    }

    public void reopenCanvasAssignment(String taskId) {
        interactor.execute(new ToggleCompletionInputData(taskId, true, true));
    }
}
