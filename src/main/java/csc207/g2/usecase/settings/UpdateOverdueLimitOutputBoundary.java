package csc207.g2.usecase.settings;

public interface UpdateOverdueLimitOutputBoundary {

    void prepareSuccessView(UpdateOverdueLimitOutputData outputData);

    void prepareFailView(String errorMessage);
}
