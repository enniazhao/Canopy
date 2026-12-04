package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Removes one page and saves the rest. The page only counts as deleted once the save works, so a failed
 * write can't make a page disappear from the screen and reappear after a restart.
 */
@RequiredArgsConstructor
public class DeleteNoteInteractor implements DeleteNoteInputBoundary {

    private final DeleteNoteOutputBoundary presenter;
    private final NotepadDataAccessInterface notepadDataAccess;

    @Override
    public void execute(DeleteNoteInputData inputData) {
        List<Note> remaining = new ArrayList<>(inputData.notes());
        boolean removed = remaining.removeIf(note -> note.id.equals(inputData.noteId()));
        if (!removed) {
            presenter.prepareFailView("That page no longer exists.");
            return;
        }
        try {
            notepadDataAccess.saveNotes(remaining);
        } catch (RuntimeException e) {
            presenter.prepareFailView("Couldn't delete the page: " + e.getMessage());
            return;
        }
        presenter.prepareSuccessView(new DeleteNoteOutputData(inputData.noteId(), remaining));
    }
}