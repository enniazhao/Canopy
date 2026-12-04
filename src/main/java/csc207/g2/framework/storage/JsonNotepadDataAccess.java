package csc207.g2.framework.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import csc207.g2.entities.Note;
import csc207.g2.usecase.notepad.NotepadDataAccessInterface;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Saves the notepad pages to one JSON file so they can be continued later. */
public class JsonNotepadDataAccess implements NotepadDataAccessInterface {

    static class Data {
        List<Note> notes = new ArrayList<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;

    public JsonNotepadDataAccess() {
        this(Path.of("notepad.json"));
    }

    public JsonNotepadDataAccess(Path file) {
        this.file = file.toAbsolutePath();
    }

    @Override
    public synchronized List<Note> loadNotes() {
        try {
            Data data = GSON.fromJson(Files.readString(file), Data.class);
            if (data != null && data.notes != null) {
                return data.notes;
            }
        } catch (NoSuchFileException ignored) {
            // First launch: no pages yet.
        } catch (JsonParseException e) {
            // Keep a copy, because the next save replaces the unreadable file.
            try {
                Files.copy(file, file.resolveSibling("notepad-unreadable.json"),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // Nothing more to do.
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
        return new ArrayList<>();
    }

    @Override
    public synchronized void saveNotes(List<Note> notes) {
        Data data = new Data();
        data.notes = new ArrayList<>(notes);
        try {
            Path temporaryFile = Files.createTempFile(file.getParent(), ".notepad-", ".tmp");
            try {
                Files.writeString(temporaryFile, GSON.toJson(data));
                Files.move(temporaryFile, file,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporaryFile);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }
}