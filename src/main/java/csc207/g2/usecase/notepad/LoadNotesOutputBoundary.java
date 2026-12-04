package csc207.g2.usecase.notepad;

public interface LoadNotesOutputBoundary {
    void prepareSuccessView(LoadNotesOutputData outputData);

    void prepareFailView(String errorMessage);
}