package csc207.g2.usecase.tasks;

public interface ToggleCompletionOutputBoundary {
    void prepareSuccessView(ToggleCompletionOutputData outputData);

    void prepareFailView(String errorMessage);
}
