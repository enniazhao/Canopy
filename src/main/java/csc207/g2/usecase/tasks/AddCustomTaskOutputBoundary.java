package csc207.g2.usecase.tasks;

public interface AddCustomTaskOutputBoundary {
    void prepareSuccessView(CustomTaskData addedTask);

    void prepareFailView(String errorMessage);
}
