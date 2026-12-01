package csc207.g2.framework.storage;

import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonLocalTaskDataAccessTest {

    @TempDir
    Path directory;

    @Test
    void missingFileLoadsEmptyData() {
        JsonLocalTaskDataAccess store = new JsonLocalTaskDataAccess(directory.resolve("tasks.json"));

        assertEquals(new LocalTaskData(), store.loadLocalData());
    }

    @Test
    void savedDataSurvivesReload() {
        Path file = directory.resolve("tasks.json");
        LocalTaskData data = new LocalTaskData(
                Set.of(42),
                List.of(new CustomTask("task-1", "Read notes", "Chapter 3", "2026-12-01", null, true)),
                Set.of(7));

        new JsonLocalTaskDataAccess(file).saveLocalData(data);

        assertEquals(data, new JsonLocalTaskDataAccess(file).loadLocalData());
    }

    @Test
    void fileSavedBeforeCoursesCouldBeHiddenLoadsWithNoneHidden() throws IOException {
        Path file = directory.resolve("tasks.json");
        Files.writeString(file, "{\"completedAssignmentIds\": [42], \"customTasks\": []}");

        LocalTaskData loaded = new JsonLocalTaskDataAccess(file).loadLocalData();

        assertEquals(Set.of(42), loaded.getCompletedAssignmentIds());
        assertEquals(Set.of(), loaded.getHiddenCourseIds());
    }

    @Test
    void unreadableFileIsBackedUpBeforeStartingEmpty() throws IOException {
        Path file = directory.resolve("tasks.json");
        Files.writeString(file, "{not json");
        JsonLocalTaskDataAccess store = new JsonLocalTaskDataAccess(file);

        assertEquals(new LocalTaskData(), store.loadLocalData());
        store.saveLocalData(new LocalTaskData());

        try (Stream<Path> files = Files.list(directory)) {
            Path backup = files
                    .filter(path -> path.getFileName().toString().startsWith("tasks-unreadable-"))
                    .findFirst()
                    .orElseThrow();
            assertEquals("{not json", Files.readString(backup));
        }
    }
}
