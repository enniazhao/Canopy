package csc207.g2.usecase.tasks;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddCustomTaskInteractorTest {

    private final InMemoryLocalTasks storage = new InMemoryLocalTasks();
    private final List<CustomTaskData> added = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private final AddCustomTaskInteractor interactor = new AddCustomTaskInteractor(new AddCustomTaskOutputBoundary() {
        @Override
        public void prepareSuccessView(CustomTaskData task) {
            added.add(task);
        }

        @Override
        public void prepareFailView(String errorMessage) {
            errors.add(errorMessage);
        }
    }, storage);

    @Test
    void savesATaskWithAUniqueId() {
        interactor.execute(new AddCustomTaskInputData("  Read notes ", "2026-12-01", 7, "Chapter 3"));
        interactor.execute(new AddCustomTaskInputData("Second", " ", null, null));

        assertEquals(2, storage.loadLocalData().getCustomTasks().size());
        assertEquals("Read notes", added.get(0).title());
        assertEquals(7, added.get(0).courseId());
        assertNull(added.get(1).dueDate());
        UUID.fromString(added.get(0).id());
        assertEquals(2, added.stream().map(CustomTaskData::id).distinct().count());
    }

    @Test
    void rejectsAnEmptyTitle() {
        interactor.execute(new AddCustomTaskInputData("   ", "", null, ""));

        assertEquals(List.of("Title is required."), errors);
        assertEquals(0, storage.saves);
    }

    @Test
    void rejectsABadDate() {
        interactor.execute(new AddCustomTaskInputData("Read", "tomorrow", null, ""));

        assertEquals(1, errors.size());
        assertEquals(0, storage.saves);
    }

    @Test
    void reportsSaveFailureWithoutCallingSuccess() {
        storage.saveError = new IllegalStateException("disk full");

        interactor.execute(new AddCustomTaskInputData("Read notes", "2026-12-01", 7, "Chapter 3"));

        assertEquals(List.of("Couldn't save the task: disk full"), errors);
        assertTrue(added.isEmpty());
        assertEquals(0, storage.saves);
    }
}
