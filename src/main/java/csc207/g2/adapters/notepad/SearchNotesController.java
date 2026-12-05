package csc207.g2.adapters.notepad;

import csc207.g2.entities.Note;
import csc207.g2.usecase.notepad.SearchNotesInputBoundary;
import csc207.g2.usecase.notepad.SearchNotesInputData;

import java.util.List;

public class SearchNotesController {

    private final SearchNotesInputBoundary interactor;

    public SearchNotesController(SearchNotesInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(List<Note> notes, String query, String courseId) {
        interactor.execute(new SearchNotesInputData(notes, query, courseId));
    }
}
