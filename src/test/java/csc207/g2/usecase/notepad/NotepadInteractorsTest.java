package csc207.g2.usecase.notepad;

import csc207.g2.entities.Note;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotepadInteractorsTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-03T12:00:00Z"), ZoneOffset.UTC);

    /** Keeps what is saved, and can be made to fail. */
    private static final class FakeNotepadStorage implements NotepadDataAccessInterface {
        private List<Note> saved = new ArrayList<>();
        private boolean failing;
        private int saves;

        @Override
        public List<Note> loadNotes() {
            if (failing) {
                throw new IllegalStateException("disk unreadable");
            }
            return new ArrayList<>(saved);
        }

        @Override
        public void saveNotes(List<Note> notes) {
            if (failing) {
                throw new IllegalStateException("disk full");
            }
            saved = new ArrayList<>(notes);
            saves++;
        }
    }

    private final FakeNotepadStorage storage = new FakeNotepadStorage();

    private static Note note(String id, String title) {
        Note note = new Note();
        note.id = id;
        note.title = title;
        return note;
    }

    // ---- load ----

    @Test
    void loadsTheSavedPages() {
        storage.saved = new ArrayList<>(List.of(note("a", "One"), note("b", "Two")));
        List<LoadNotesOutputData> results = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        new LoadNotesInteractor(new LoadNotesOutputBoundary() {
            @Override
            public void prepareSuccessView(LoadNotesOutputData outputData) {
                results.add(outputData);
            }

            @Override
            public void prepareFailView(String errorMessage) {
                errors.add(errorMessage);
            }
        }, storage).execute();

        assertEquals(2, results.get(0).notes().size());
        assertTrue(errors.isEmpty());
    }

    @Test
    void reportsAnUnreadableFile() {
        storage.failing = true;
        List<String> errors = new ArrayList<>();

        new LoadNotesInteractor(new LoadNotesOutputBoundary() {
            @Override
            public void prepareSuccessView(LoadNotesOutputData outputData) {
                errors.add("unexpected success");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                errors.add(errorMessage);
            }
        }, storage).execute();

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).startsWith("Couldn't read your notes"));
    }

    // ---- save ----

    private SaveNotesInteractor saver(List<SaveNotesOutputData> results, List<String> errors, List<Boolean> autos) {
        return new SaveNotesInteractor(new SaveNotesOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveNotesOutputData outputData) {
                results.add(outputData);
            }

            @Override
            public void prepareFailView(String errorMessage, boolean autosave) {
                errors.add(errorMessage);
                autos.add(autosave);
            }
        }, storage, CLOCK);
    }

    @Test
    void savesAllPagesAndReportsWhen() {
        List<SaveNotesOutputData> results = new ArrayList<>();

        saver(results, new ArrayList<>(), new ArrayList<>())
                .execute(new SaveNotesInputData(List.of(note("a", "One")), false));

        assertEquals(1, storage.saved.size());
        assertEquals(LocalDateTime.of(2026, 12, 3, 12, 0), results.get(0).savedAt());
        assertFalse(results.get(0).autosave());
    }

    @Test
    void anAutosaveIsMarkedSoTheScreenStaysQuiet() {
        List<SaveNotesOutputData> results = new ArrayList<>();

        saver(results, new ArrayList<>(), new ArrayList<>())
                .execute(new SaveNotesInputData(List.of(note("a", "One")), true));

        assertTrue(results.get(0).autosave());
    }

    @Test
    void aFailedSaveIsReportedAndKeepsTheOldFile() {
        storage.saved = new ArrayList<>(List.of(note("old", "Old")));
        storage.failing = true;
        List<String> errors = new ArrayList<>();
        List<Boolean> autos = new ArrayList<>();

        saver(new ArrayList<>(), errors, autos)
                .execute(new SaveNotesInputData(List.of(note("a", "One")), true));

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).startsWith("Couldn't save the notepad"));
        assertTrue(autos.get(0));
        assertEquals("old", storage.saved.get(0).id);
    }

    // ---- delete ----

    private DeleteNoteInteractor deleter(List<DeleteNoteOutputData> results, List<String> errors) {
        return new DeleteNoteInteractor(new DeleteNoteOutputBoundary() {
            @Override
            public void prepareSuccessView(DeleteNoteOutputData outputData) {
                results.add(outputData);
            }

            @Override
            public void prepareFailView(String errorMessage) {
                errors.add(errorMessage);
            }
        }, storage);
    }

    @Test
    void deletesOnePageAndSavesTheRest() {
        List<DeleteNoteOutputData> results = new ArrayList<>();
        List<Note> notes = List.of(note("a", "One"), note("b", "Two"), note("c", "Three"));

        deleter(results, new ArrayList<>()).execute(new DeleteNoteInputData(notes, "b"));

        assertEquals(List.of("a", "c"), results.get(0).notes().stream().map(n -> n.id).toList());
        assertEquals(List.of("a", "c"), storage.saved.stream().map(n -> n.id).toList());
    }

    @Test
    void aFailedSaveKeepsThePageInsteadOfDeletingIt() {
        storage.failing = true;
        List<DeleteNoteOutputData> results = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        List<Note> notes = List.of(note("a", "One"), note("b", "Two"));

        deleter(results, errors).execute(new DeleteNoteInputData(notes, "a"));

        assertTrue(results.isEmpty());
        assertEquals(1, errors.size());
        assertEquals(2, notes.size());
    }

    @Test
    void anUnknownPageChangesNothing() {
        List<String> errors = new ArrayList<>();

        deleter(new ArrayList<>(), errors)
                .execute(new DeleteNoteInputData(List.of(note("a", "One")), "missing"));

        assertEquals(1, errors.size());
        assertEquals(0, storage.saves);
    }
}
