package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Finds the notes whose title or body contains every word of the query
 * (case-insensitive), optionally limited to one course.
 */
public class SearchNotesInteractor implements SearchNotesInputBoundary {

    private final SearchNotesOutputBoundary presenter;

    public SearchNotesInteractor(SearchNotesOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void execute(SearchNotesInputData inputData) {
        final String[] terms = splitTerms(inputData.query());
        final List<String> ids = new ArrayList<>();
        for (Note note : inputData.notes()) {
            if (matchesCourse(note, inputData.courseId()) && matchesAll(note, terms)) {
                ids.add(note.id);
            }
        }
        presenter.prepareSuccessView(new SearchNotesOutputData(inputData.query(), ids));
    }

    private static String[] splitTerms(String query) {
        if (query == null || query.isBlank()) {
            return new String[0];
        }
        return query.trim().toLowerCase(Locale.ROOT).split("\\s+");
    }

    private static boolean matchesCourse(Note note, String courseId) {
        return courseId == null || courseId.equals(note.courseId);
    }

    private static boolean matchesAll(Note note, String[] terms) {
        final String text = ((note.title == null ? "" : note.title) + " "
                + (note.body == null ? "" : note.body)).toLowerCase(Locale.ROOT);
        for (String term : terms) {
            if (!text.contains(term)) {
                return false;
            }
        }
        return true;
    }
}
