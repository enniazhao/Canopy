package csc207.g2.adapters.tasks;

import csc207.g2.usecase.tasks.DeleteCustomTaskInputBoundary;
import csc207.g2.usecase.tasks.DeleteCustomTaskInputData;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteCustomTaskController {

    private final DeleteCustomTaskInputBoundary interactor;

    public void execute(String taskId) {
        interactor.execute(new DeleteCustomTaskInputData(taskId));
    }
}
