package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchNotesInteractorTest {

    private final List<SearchNotesOutputData> results = new ArrayList<>();
    private final SearchNotesInteractor interactor = new SearchNotesInteractor(results::add);

    private static Note note(String id, String title, String body, String courseId) {
        Note n = new Note();
        n.id = id;
        n.title = title;
        n.body = body;
        n.courseId = courseId;
        return n;
    }

    private List<Note> sample() {
        return List.of(
                note("1", "Lecture 3", "Graphs and BFS", "csc207"),
                note("2", "Shopping", "milk eggs", null),
                note("3", "Lab notes", "Clean Architecture graphs", "csc207"));
    }

    @Test
    void blankQueryReturnsEverything() {
        interactor.execute(new SearchNotesInputData(sample(), "   ", null));
        assertEquals(List.of("1", "2", "3"), results.get(0).matchingNoteIds());
    }

    @Test
    void matchesTitleOrBodyIgnoringCase() {
        interactor.execute(new SearchNotesInputData(sample(), "GRAPHS", null));
        assertEquals(List.of("1", "3"), results.get(0).matchingNoteIds());
    }

    @Test
    void allWordsMustMatch() {
        interactor.execute(new SearchNotesInputData(sample(), "graphs architecture", null));
        assertEquals(List.of("3"), results.get(0).matchingNoteIds());
    }

    @Test
    void courseFilterLimitsResults() {
        interactor.execute(new SearchNotesInputData(sample(), "", "csc207"));
        assertEquals(List.of("1", "3"), results.get(0).matchingNoteIds());
    }

    @Test
    void noMatchGivesEmptyList() {
        interactor.execute(new SearchNotesInputData(sample(), "zebra", null));
        assertEquals(List.of(), results.get(0).matchingNoteIds());
    }
}
