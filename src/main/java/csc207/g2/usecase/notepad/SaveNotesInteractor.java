package csc207.g2.usecase.notepad;

import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;

/** Saves every notepad page. A failed write is reported and changes nothing. */
@RequiredArgsConstructor
public class SaveNotesInteractor implements SaveNotesInputBoundary {

    private final SaveNotesOutputBoundary presenter;
    private final NotepadDataAccessInterface notepadDataAccess;
    private final Clock clock;

    @Override
    public void execute(SaveNotesInputData inputData) {
        try {
            notepadDataAccess.saveNotes(inputData.notes());
        } catch (RuntimeException e) {
            presenter.prepareFailView("Couldn't save the notepad: " + e.getMessage(), inputData.autosave());
            return;
        }
        presenter.prepareSuccessView(new SaveNotesOutputData(LocalDateTime.now(clock), inputData.autosave()));
    }
}