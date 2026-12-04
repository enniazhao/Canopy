package csc207.g2.framework.storage;

import csc207.g2.entities.Note;
import csc207.g2.entities.NotepadRun;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonNotepadDataAccessTest {

    @Test
    void savesAndReloadsFormattedRuns(@TempDir Path dir) {
        JsonNotepadDataAccess storage = new JsonNotepadDataAccess(dir.resolve("notepad.json"));
        Note note = new Note();
        note.title = "Formatted";
        NotepadRun run = new NotepadRun();
        run.text = "Hello";
        run.bold = true;
        run.size = 24;
        note.runs = List.of(run);

        storage.saveNotes(List.of(note));
        List<Note> loaded = storage.loadNotes();

        assertEquals(1, loaded.size());
        assertEquals("Formatted", loaded.get(0).title);
        assertTrue(loaded.get(0).runs.get(0).bold);
        assertEquals(24, loaded.get(0).runs.get(0).size);
    }

    @Test
    void loadsAnOldFileWithoutRuns(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("notepad.json");
        Files.writeString(file, "{\"notes\":[{\"id\":\"1\",\"title\":\"Old\",\"body\":\"hi\"}]}");

        List<Note> loaded = new JsonNotepadDataAccess(file).loadNotes();

        assertEquals("hi", loaded.get(0).body);
        assertNull(loaded.get(0).runs);
    }

    @Test
    void savesAndReloadsFontHighlightAlignmentAndSpacing(@TempDir Path dir) {
        JsonNotepadDataAccess storage = new JsonNotepadDataAccess(dir.resolve("notepad.json"));
        Note note = new Note();
        NotepadRun run = new NotepadRun();
        run.text = "Centered";
        run.family = "Monospaced";
        run.highlight = "YELLOW";
        run.align = "CENTER";
        run.lineSpacing = 0.5f;
        note.runs = List.of(run);

        storage.saveNotes(List.of(note));
        Note loaded = storage.loadNotes().get(0);

        assertEquals("Monospaced", loaded.runs.get(0).family);
        assertEquals("YELLOW", loaded.runs.get(0).highlight);
        assertEquals("CENTER", loaded.runs.get(0).align);
        assertEquals(0.5f, loaded.runs.get(0).lineSpacing, 0.0001f);
    }

    @Test
    void savesAndReloadsATable(@TempDir Path dir) {
        JsonNotepadDataAccess storage = new JsonNotepadDataAccess(dir.resolve("notepad.json"));
        Note note = new Note();
        NotepadRun table = new NotepadRun();
        table.text = " ";
        table.table = List.of(List.of("Name", "Mark"), List.of("Lab 1", "9/10"));
        note.runs = List.of(table);

        storage.saveNotes(List.of(note));
        NotepadRun loaded = storage.loadNotes().get(0).runs.get(0);

        assertEquals(2, loaded.table.size());
        assertEquals("9/10", loaded.table.get(1).get(1));
    }
}