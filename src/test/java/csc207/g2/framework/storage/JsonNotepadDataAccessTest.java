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
}