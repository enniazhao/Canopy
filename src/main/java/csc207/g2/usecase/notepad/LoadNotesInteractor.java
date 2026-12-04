package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** Reads the saved notepad pages. */
@RequiredArgsConstructor
public class LoadNotesInteractor implements LoadNotesInputBoundary {

    private final LoadNotesOutputBoundary presenter;
    private final NotepadDataAccessInterface notepadDataAccess;

    @Override
    public void execute() {
        List<Note> notes;
        try {
            notes = new ArrayList<>(notepadDataAccess.loadNotes());
        } catch (RuntimeException e) {
            presenter.prepareFailView("Couldn't read your notes: " + e.getMessage());
            return;
        }
        presenter.prepareSuccessView(new LoadNotesOutputData(notes));
    }
}