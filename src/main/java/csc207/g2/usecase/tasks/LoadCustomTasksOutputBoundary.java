package csc207.g2.usecase.tasks;

import java.util.List;

public interface LoadCustomTasksOutputBoundary {
    void prepareSuccessView(List<CustomTaskData> tasks);

    void prepareFailView(String errorMessage);
}
