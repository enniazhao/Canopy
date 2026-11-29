package csc207.g2.usecase.sync;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.Course;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import csc207.g2.usecase.tasks.InMemoryLocalTasks;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SyncCoursesInteractorTest {

    private final RecordingPresenter presenter = new RecordingPresenter();

    @Test
    void oneFailingCourseDoesNotHideTheOthers() {
        new SyncCoursesInteractor(presenter, canvasFailingFor(Set.of(2)), new InMemoryLocalTasks()).execute();

        assertNull(presenter.error);
        assertEquals(Set.of(1), presenter.output.assignmentGroupsByCourseId().keySet());
        assertEquals(List.of(2), presenter.output.failedCourses().stream().map(Course::getId).toList());
    }

    @Test
    void failsWhenNoCourseCanBeLoaded() {
        new SyncCoursesInteractor(presenter, canvasFailingFor(Set.of(1, 2)), new InMemoryLocalTasks()).execute();

        assertNull(presenter.output);
        assertEquals("Couldn't sync with Canvas: no access", presenter.error);
    }

    private static CanvasDataAccessInterface canvasFailingFor(Set<Integer> failingIds) {
        return new CanvasDataAccessInterface() {
            @Override
            public List<Course> getCourses() {
                return List.of(new Course(1, "CSC207", "Software Design"), new Course(2, "MAT223", "Algebra"));
            }

            @Override
            public List<AssignmentGroup> getAssignmentGroups(int id) {
                if (failingIds.contains(id)) {
                    throw new IllegalStateException("no access");
                }
                return List.of();
            }

            @Override
            public boolean validateCredentials(Configuration config) {
                return true;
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
