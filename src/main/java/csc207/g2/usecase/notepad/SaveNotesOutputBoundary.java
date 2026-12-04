package csc207.g2.usecase.notepad;

public interface SaveNotesOutputBoundary {
    void prepareSuccessView(SaveNotesOutputData outputData);

    void prepareFailView(String errorMessage, boolean autosave);
}