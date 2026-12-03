package csc207.g2.framework.storage;

import csc207.g2.framework.storage.JsonNotepadDataAccess.Note;
import csc207.g2.framework.storage.JsonNotepadDataAccess.Run;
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
        Run run = new Run();
        run.text = "Hello";
        run.bold = true;
        run.size = 24;
        note.runs = List.of(run);

        storage.save(List.of(note));
        List<Note> loaded = storage.load();

        assertEquals(1, loaded.size());
        assertEquals("Formatted", loaded.get(0).title);
        assertTrue(loaded.get(0).runs.get(0).bold);
        assertEquals(24, loaded.get(0).runs.get(0).size);
    }

    @Test
    void loadsAnOldFileWithoutRuns(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("notepad.json");
        Files.writeString(file, "{\"notes\":[{\"id\":\"1\",\"title\":\"Old\",\"body\":\"hi\"}]}");

        List<Note> loaded = new JsonNotepadDataAccess(file).load();

        assertEquals("hi", loaded.get(0).body);
        assertNull(loaded.get(0).runs);
    }

    @Test
    void savesAndReloadsFontHighlightAlignmentAndSpacing(@TempDir Path dir) {
        JsonNotepadDataAccess storage = new JsonNotepadDataAccess(dir.resolve("notepad.json"));
        Note note = new Note();
        Run run = new Run();
        run.text = "Centered";
        run.family = "Monospaced";
        run.highlight = "YELLOW";
        run.align = "CENTER";
        note.runs = List.of(run);
        run.lineSpacing = 0.5f;

        storage.save(List.of(note));
        Note loaded = storage.load().get(0);

        assertEquals("Monospaced", loaded.runs.get(0).family);
        assertEquals("YELLOW", loaded.runs.get(0).highlight);
        assertEquals("CENTER", loaded.runs.get(0).align);
        assertEquals(0.5f, loaded.runs.get(0).lineSpacing, 0.0001f);
    }

    @Test
    void savesAndReloadsATable(@TempDir Path dir) {
        JsonNotepadDataAccess storage = new JsonNotepadDataAccess(dir.resolve("notepad.json"));
        Note note = new Note();
        Run table = new Run();
        table.text = " ";
        table.table = List.of(List.of("Name", "Mark"), List.of("Lab 1", "9/10"));
        note.runs = List.of(table);

        storage.save(List.of(note));
        Run loaded = storage.load().get(0).runs.get(0);

        assertEquals(2, loaded.table.size());
        assertEquals("9/10", loaded.table.get(1).get(1));
    }
}