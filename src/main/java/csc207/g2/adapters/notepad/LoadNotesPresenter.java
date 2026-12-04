package csc207.g2.adapters.notepad;

import csc207.g2.usecase.notepad.LoadNotesOutputBoundary;
import csc207.g2.usecase.notepad.LoadNotesOutputData;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LoadNotesPresenter implements LoadNotesOutputBoundary {

    private final NotepadViewModel viewModel;

    @Override
    public void prepareSuccessView(LoadNotesOutputData outputData) {
        viewModel.setNotes(outputData.notes());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setNotes(java.util.List.of());
        viewModel.setMessage(errorMessage, true);
    }
}