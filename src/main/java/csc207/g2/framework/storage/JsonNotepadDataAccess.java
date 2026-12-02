package csc207.g2.framework.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Saves the notepad pages to one JSON file so they can be continued later. */
public class JsonNotepadDataAccess {

    /** One notepad page. */
    public static class Note {
        public String id = UUID.randomUUID().toString();
        public String title = "Untitled";
        public String body = "";
        public List<Run> runs;
        public float lineSpacing;

        @Override
        public String toString() {
            return title == null || title.isBlank() ? "Untitled" : title;
        }
    }

    /** One stretch of text with the same formatting. */
    public static class Run {
        public String text = "";
        public boolean bold;
        public boolean italic;
        public boolean underline;
        public int size = 14;
        public String family = "SansSerif";
        public String highlight = "";
        public String align = "LEFT";
        public float lineSpacing;
        public List<List<String>> table;
    }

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

    public synchronized List<Note> load() {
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

    public synchronized void save(List<Note> notes) {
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