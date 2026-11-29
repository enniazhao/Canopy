package csc207.g2.usecase.sync;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.usecase.tasks.InMemoryLocalTasks;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SyncCoursesInteractorTest {

    private final RecordingPresenter presenter = new RecordingPresenter();

    @Test
    void oneFailingCourseDoesNotHideTheOthers() {
        new SyncCoursesInteractor(presenter, canvasFailingFor(Set.of(2)), new InMemoryLocalTasks()).execute();

        assertNull(presenter.error);
        SyncedCourse loaded = presenter.output.courses().get(0);
        assertEquals("CSC207", loaded.code());
        assertTrue(loaded.loaded());
        assertEquals("Lab 1", loaded.groups().get(0).assignments().get(0).title());
        SyncedCourse failed = presenter.output.courses().get(1);
        assertFalse(failed.loaded());
        assertTrue(failed.groups().isEmpty());
    }

    @Test
    void failsWhenNoCourseCanBeLoaded() {
        new SyncCoursesInteractor(presenter, canvasFailingFor(Set.of(1, 2)), new InMemoryLocalTasks()).execute();

        assertNull(presenter.output);
        assertEquals("Couldn't sync with Canvas: no access", presenter.error);
    }

    private static SyncCanvasDataAccessInterface canvasFailingFor(Set<Integer> failingIds) {
        return new SyncCanvasDataAccessInterface() {
            @Override
            public List<Course> getCourses() {
                return List.of(new Course(1, "CSC207H1F", "Software Design"), new Course(2, "MAT223", "Algebra"));
            }

            @Override
            public List<AssignmentGroup> getAssignmentGroups(int id) {
                if (failingIds.contains(id)) {
                    throw new IllegalStateException("no access");
                }
                Assignment assignment = new Assignment();
                assignment.setId(10);
                assignment.setName("Lab 1");
                return List.of(new AssignmentGroup("Labs", null, 10, null, List.of(assignment)));
            }
        };
    }

    private static final class RecordingPresenter implements SyncCoursesOutputBoundary {
        private SyncCoursesOutputData output;
        private String error;

        @Override
        public void prepareSyncStarted() {
        }

        @Override
        public void prepareSuccessView(SyncCoursesOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
