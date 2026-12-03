package csc207.g2.usecase.tasks;

public interface SetCustomDueDateOutputBoundary {
    void prepareSuccessView(SetCustomDueDateOutputData outputData);

    void prepareFailView(String errorMessage);
}