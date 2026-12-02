package csc207.g2.framework.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import csc207.g2.adapters.dashboard.CourseGroup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

/** Saves which section (Active, Miscellaneous, Archived) each course is in. */
public class JsonCourseGroupDataAccess {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;

    public JsonCourseGroupDataAccess() {
        this(Path.of("course-groups.json"));
    }

    public JsonCourseGroupDataAccess(Path file) {
        this.file = file.toAbsolutePath();
    }

    public synchronized Map<String, CourseGroup> load() {
        try {
            Map<String, CourseGroup> data = GSON.fromJson(Files.readString(file),
                    new com.google.gson.reflect.TypeToken<HashMap<String, CourseGroup>>() { }.getType());
            if (data != null) {
                return new HashMap<>(data);
            }
        } catch (NoSuchFileException ignored) {
            // First launch: every course starts in Active.
        } catch (JsonParseException e) {
            try {
                Files.copy(file, file.resolveSibling("course-groups-unreadable.json"),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // Nothing more to do.
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
        return new HashMap<>();
    }

    public synchronized void save(Map<String, CourseGroup> groups) {
        try {
            Path temporaryFile = Files.createTempFile(file.getParent(), ".course-groups-", ".tmp");
            try {
                Files.writeString(temporaryFile, GSON.toJson(groups));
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