package csc207.g2.adapters.notepad;

import csc207.g2.entities.Note;
import csc207.g2.usecase.notepad.SaveNotesInputBoundary;
import csc207.g2.usecase.notepad.SaveNotesInputData;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class SaveNotesController {

    private final SaveNotesInputBoundary interactor;

    public void execute(List<Note> notes, boolean autosave) {
        interactor.execute(new SaveNotesInputData(notes, autosave));
    }
}