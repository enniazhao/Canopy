package csc207.g2.adapters.tasks;

import csc207.g2.usecase.tasks.LoadCustomTasksInputBoundary;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LoadCustomTasksController {

    private final LoadCustomTasksInputBoundary interactor;

    public void execute() {
        interactor.execute();
    }
}
