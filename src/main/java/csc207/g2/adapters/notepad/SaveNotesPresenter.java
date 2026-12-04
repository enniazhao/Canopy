package csc207.g2.adapters.notepad;

import csc207.g2.usecase.notepad.SaveNotesOutputBoundary;
import csc207.g2.usecase.notepad.SaveNotesOutputData;
import lombok.RequiredArgsConstructor;

import java.time.format.DateTimeFormatter;

@RequiredArgsConstructor
public class SaveNotesPresenter implements SaveNotesOutputBoundary {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm:ss a");

    private final NotepadViewModel viewModel;

    @Override
    public void prepareSuccessView(SaveNotesOutputData outputData) {
        viewModel.setStatus("Saved " + outputData.savedAt().format(TIME));
        if (!outputData.autosave()) {
            viewModel.setMessage("Notepad saved.", false);
        }
    }

    @Override
    public void prepareFailView(String errorMessage, boolean autosave) {
        viewModel.setStatus("Couldn't save");
        viewModel.setMessage(errorMessage, true);
    }
}