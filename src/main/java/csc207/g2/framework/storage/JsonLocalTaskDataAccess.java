package csc207.g2.framework.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.time.LocalDateTime;
import java.util.HashMap;

public class JsonLocalTaskDataAccess implements LocalTaskDataAccessInterface {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (value, type, context) -> new JsonPrimitive(value.toString()))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonDeserializer<LocalDateTime>) (json, type, context) -> LocalDateTime.parse(json.getAsString()))
            .create();

    private final Path tasksFile;

    public JsonLocalTaskDataAccess() {
        this(Path.of("tasks.json"));
    }

    public JsonLocalTaskDataAccess(Path tasksFile) {
        this.tasksFile = tasksFile.toAbsolutePath();
    }

    @Override
    public synchronized LocalTaskData loadLocalData() {
        LocalTaskData data = null;
        try {
            data = GSON.fromJson(Files.readString(tasksFile), LocalTaskData.class);
        } catch (NoSuchFileException ignored) {
            // First launch starts with empty data.
        } catch (JsonParseException e) {
            // Keep a copy, because the next save replaces the unreadable file.
            backUpUnreadableFile();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + tasksFile, e);
        }
        if (data == null) {
            return new LocalTaskData();
        }
        // A hand-edited file can hold explicit nulls.
        if (data.getCompletedAssignmentIds() == null) {
            data.setCompletedAssignmentIds(new HashSet<>());
        }
        if (data.getCustomTasks() == null) {
            data.setCustomTasks(new ArrayList<>());
        }
        if (data.getCustomDueDates() == null) {
            data.setCustomDueDates(new HashMap<>());
        }
        if (data.getReopenedAssignmentIds() == null) {
            data.setReopenedAssignmentIds(new HashSet<>());
        }
        return data;
    }

    private void backUpUnreadableFile() {
        try {
            Path backup = Files.createTempFile(tasksFile.getParent(), "tasks-unreadable-", ".json");
            Files.copy(tasksFile, backup, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not back up " + tasksFile, e);
        }
    }

    @Override
    public synchronized void saveLocalData(LocalTaskData data) {
        Objects.requireNonNull(data, "data");
        try {
            Path temporaryFile = Files.createTempFile(tasksFile.getParent(), ".tasks-", ".tmp");
            try {
                Files.writeString(temporaryFile, GSON.toJson(data));
                Files.move(temporaryFile, tasksFile,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporaryFile);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + tasksFile, e);
        }
    }
}