package csc207.g2.framework.storage;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.entities.SubmissionState;
import csc207.g2.usecase.sync.CanvasSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonCourseCacheDataAccessTest {

    @TempDir
    Path directory;

    @Test
    void missingFileLoadsNothing() {
        assertEquals(Optional.empty(), cache().loadSnapshot());
    }

    @Test
    void savedSnapshotSurvivesReload() {
        Assignment lab = new Assignment(10, "Lab 1", "<p>Write the tests</p>", 5f, "2026-12-01T04:59:00Z",
                "https://canvas.example/courses/1/assignments/10", 1, 20f, SubmissionState.GRADED,
                "2026-11-30T20:00:00Z", "5");
        cache().saveSnapshot(new CanvasSnapshot(
                List.of(new Course(1, "CSC207H1F", "Software Design"), new Course(2, null, "Linear Algebra I")),
                Map.of(1, List.of(new AssignmentGroup("Labs", null, 20f, null, List.of(lab))))));

        CanvasSnapshot loaded = cache().loadSnapshot().orElseThrow();

        assertEquals(List.of("CSC207", "Linear Algebra I"),
                loaded.courses().stream().map(Course::getFormattedCode).toList());
        assertEquals(List.of(1, 2), loaded.courses().stream().map(Course::getId).toList());
        assertEquals(1, loaded.groupsByCourseId().size());
        AssignmentGroup group = loaded.groupsByCourseId().get(1).get(0);
        assertEquals("Labs", group.getName());
        assertEquals(20f, group.getWeight());
        assertEquals(List.of(lab), group.getAssignments());
        assertTrue(group.getAssignments().get(0).isSubmitted());
        assertTrue(group.getAssignments().get(0).isGraded());
        assertEquals("5", group.getAssignments().get(0).getGrade());
    }

    @Test
    void damagedFileLoadsNothing() throws IOException {
        Files.writeString(directory.resolve("canvas-cache.json"), "{\"courses\": [nonsense");
        assertEquals(Optional.empty(), cache().loadSnapshot());

        Files.writeString(directory.resolve("canvas-cache.json"), "{}");
        assertEquals(Optional.empty(), cache().loadSnapshot());
    }

    @Test
    void clearingRemovesTheSnapshot() {
        cache().saveSnapshot(new CanvasSnapshot(List.of(new Course(1, "CSC207H1F", "Software Design")), Map.of()));

        assertTrue(cache().clearSnapshot());

        assertEquals(Optional.empty(), cache().loadSnapshot());
        assertFalse(Files.exists(directory.resolve("canvas-cache.json")));
        assertTrue(cache().clearSnapshot());
    }

    private JsonCourseCacheDataAccess cache() {
        return new JsonCourseCacheDataAccess(directory.resolve("canvas-cache.json"));
    }
}
