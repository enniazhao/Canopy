package csc207.g2.adapters.notepad;

import csc207.g2.entities.Note;
import csc207.g2.usecase.notepad.DeleteNoteInputBoundary;
import csc207.g2.usecase.notepad.DeleteNoteInputData;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class DeleteNoteController {

    private final DeleteNoteInputBoundary interactor;

    public void execute(List<Note> notes, String noteId) {
        interactor.execute(new DeleteNoteInputData(notes, noteId));
    }
}