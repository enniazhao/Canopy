package csc207.g2.usecase.tasks;

import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoadCustomTasksInteractorTest {

    private final InMemoryLocalTasks storage = new InMemoryLocalTasks();
    private final List<List<CustomTaskData>> loaded = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private final LoadCustomTasksInteractor interactor = new LoadCustomTasksInteractor(
            new LoadCustomTasksOutputBoundary() {
                @Override
                public void prepareSuccessView(List<CustomTaskData> tasks) {
                    loaded.add(tasks);
                }

                @Override
                public void prepareFailView(String errorMessage) {
                    errors.add(errorMessage);
                }
            }, storage);

    @Test
    void loadsSavedTasksAndMapsAllFields() {
        LocalTaskData data = new LocalTaskData();
        data.getCustomTasks().add(new CustomTask("t1", "Read notes", "Chapter 3", "2026-12-01", 7, true));
        data.getCustomTasks().add(new CustomTask("t2", "Buy notebook", "", null, null, false));
        storage.saveLocalData(data);

        interactor.execute();

        assertTrue(errors.isEmpty());
        assertEquals(1, loaded.size());
        List<CustomTaskData> tasks = loaded.get(0);
        assertEquals(2, tasks.size());

        CustomTaskData first = tasks.get(0);
        assertEquals("t1", first.id());
        assertEquals("Read notes", first.title());
        assertEquals("Chapter 3", first.notes());
        assertEquals("2026-12-01", first.dueDate());
        assertEquals(7, first.courseId());
        assertTrue(first.completed());

        CustomTaskData second = tasks.get(1);
        assertEquals("t2", second.id());
        assertEquals("Buy notebook", second.title());
        assertEquals("", second.notes());
        assertNull(second.dueDate());
        assertNull(second.courseId());
        assertFalse(second.completed());
    }

    @Test
    void reportsLoadFailureWithoutCallingSuccess() {
        storage.loadError = new IllegalStateException("disk unreadable");

        interactor.execute();

        assertEquals(List.of("Couldn't load your tasks: disk unreadable"), errors);
        assertTrue(loaded.isEmpty());
    }
}
