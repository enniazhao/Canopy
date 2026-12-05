package csc207.g2.usecase.sync;

public interface SyncCoursesOutputBoundary {
    void prepareSyncStarted();

    void prepareSuccessView(SyncCoursesOutputData outputData);

    void prepareFailView(String errorMessage);
}