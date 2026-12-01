package csc207.g2.usecase.courses;

import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.tasks.InMemoryLocalTasks;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SetCourseHiddenInteractorTest {

    private final InMemoryLocalTasks storage = new InMemoryLocalTasks();
    private final List<Set<Integer>> results = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private final SetCourseHiddenOutputBoundary presenter = new SetCourseHiddenOutputBoundary() {
        @Override
        public void prepareSuccessView(SetCourseHiddenOutputData outputData) {
            results.add(outputData.hiddenCourseIds());
        }

        @Override
        public void prepareFailView(String errorMessage) {
            errors.add(errorMessage);
        }
    };

    @Test
    void hidesACourseAndShowsItAgain() {
        SetCourseHiddenInteractor interactor = new SetCourseHiddenInteractor(presenter, storage);

        interactor.execute(new SetCourseHiddenInputData(1, true));
        interactor.execute(new SetCourseHiddenInputData(2, true));
        assertEquals(Set.of(1, 2), storage.loadLocalData().getHiddenCourseIds());

        interactor.execute(new SetCourseHiddenInputData(1, false));
        assertEquals(Set.of(2), storage.loadLocalData().getHiddenCourseIds());
        assertEquals(List.of(Set.of(1), Set.of(1, 2), Set.of(2)), results);
        assertTrue(errors.isEmpty());
    }

    @Test
    void keepsCompletedAssignmentsWhenHiding() {
        storage.saveLocalData(new LocalTaskData(Set.of(42), List.of()));

        new SetCourseHiddenInteractor(presenter, storage).execute(new SetCourseHiddenInputData(1, true));

        assertEquals(Set.of(42), storage.loadLocalData().getCompletedAssignmentIds());
    }

    @Test
    void doesNotSaveWhenNothingChanges() {
        SetCourseHiddenInteractor interactor = new SetCourseHiddenInteractor(presenter, storage);
        interactor.execute(new SetCourseHiddenInputData(1, false));

        assertEquals(0, storage.saves);
        assertEquals(List.of(Set.of()), results);
    }

    @Test
    void reportsAFailedSave() {
        LocalTaskDataAccessInterface broken = new LocalTaskDataAccessInterface() {
            @Override
            public LocalTaskData loadLocalData() {
                return new LocalTaskData();
            }

            @Override
            public void saveLocalData(LocalTaskData data) {
                throw new IllegalStateException("disk full");
            }
        };

        new SetCourseHiddenInteractor(presenter, broken).execute(new SetCourseHiddenInputData(1, true));

        assertEquals(List.of("Couldn't hide the course: disk full"), errors);
        assertTrue(results.isEmpty());
    }
}
