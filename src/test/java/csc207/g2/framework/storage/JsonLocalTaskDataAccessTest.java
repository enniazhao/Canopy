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
import java.time.LocalDateTime;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
                List.of(
                        new CustomTask("task-1", "Read notes", "Chapter 3", "2026-12-01", null, true),
                        new CustomTask("task-2", "Confirm requirements", "15 min", "2026-12-06", 458268, false,
                                "PD1 Make-up Assignment")));

        new JsonLocalTaskDataAccess(file).saveLocalData(data);

        assertEquals(data, new JsonLocalTaskDataAccess(file).loadLocalData());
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

    @Test
    void savesAndReloadsCustomDueDates(@TempDir Path dir) {
        JsonLocalTaskDataAccess access = new JsonLocalTaskDataAccess(dir.resolve("tasks.json"));
        LocalTaskData data = new LocalTaskData();
        data.getCustomDueDates().put("9001", LocalDateTime.of(2026, 12, 4, 17, 0));

        access.saveLocalData(data);
        LocalTaskData loaded = access.loadLocalData();

        assertEquals(LocalDateTime.of(2026, 12, 4, 17, 0), loaded.getCustomDueDates().get("9001"));
    }

    @Test
    void anOldFileWithoutCustomDueDatesStillLoads(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("tasks.json");
        Files.writeString(file, "{\"completedAssignmentIds\":[1],\"customTasks\":[]}");

        LocalTaskData loaded = new JsonLocalTaskDataAccess(file).loadLocalData();

        assertTrue(loaded.getCustomDueDates().isEmpty());
        assertTrue(loaded.getCompletedAssignmentIds().contains(1));
    }
}
