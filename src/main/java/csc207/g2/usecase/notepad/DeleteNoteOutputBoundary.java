package csc207.g2.usecase.notepad;

public interface DeleteNoteOutputBoundary {
    void prepareSuccessView(DeleteNoteOutputData outputData);

    void prepareFailView(String errorMessage);
}