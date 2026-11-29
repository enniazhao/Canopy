package csc207.g2.usecase.tasks;

public interface DeleteCustomTaskOutputBoundary {
    void prepareSuccessView(String deletedTaskId);

    void prepareFailView(String errorMessage);
}
