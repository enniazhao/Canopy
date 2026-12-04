package csc207.g2.adapters.notepad;

import csc207.g2.usecase.notepad.DeleteNoteOutputBoundary;
import csc207.g2.usecase.notepad.DeleteNoteOutputData;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteNotePresenter implements DeleteNoteOutputBoundary {

    private final NotepadViewModel viewModel;

    @Override
    public void prepareSuccessView(DeleteNoteOutputData outputData) {
        viewModel.setDeleted(outputData.noteId(), outputData.notes());
        viewModel.setMessage("Page deleted.", false);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setMessage(errorMessage, true);
    }
}