package csc207.g2.usecase.tasks;

import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteCustomTaskInteractorTest {

    private final InMemoryLocalTasks storage = new InMemoryLocalTasks();
    private final List<String> events = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private final DeleteCustomTaskInteractor interactor = new DeleteCustomTaskInteractor(
            new DeleteCustomTaskOutputBoundary() {
                @Override
                public void prepareSuccessView(String deletedTaskId) {
                    events.add("deleted " + deletedTaskId);
                }

                @Override
                public void prepareFailView(String errorMessage) {
                    events.add("failed");
                    errors.add(errorMessage);
                }
            }, storage);

    @Test
    void removesTheTaskAndSaves() {
        LocalTaskData data = new LocalTaskData();
        data.getCustomTasks().add(new CustomTask("a", "Read", "", null, null, false));
        storage.saveLocalData(data);

        interactor.execute(new DeleteCustomTaskInputData("a"));

        assertTrue(storage.loadLocalData().getCustomTasks().isEmpty());
        assertEquals(List.of("deleted a"), events);
    }

    @Test
    void reportsAMissingTask() {
        interactor.execute(new DeleteCustomTaskInputData("missing"));

        assertEquals(List.of("failed"), events);
        assertEquals(0, storage.saves);
    }

    @Test
    void reportsSaveFailureWithoutCallingSuccess() {
        LocalTaskData data = new LocalTaskData();
        data.getCustomTasks().add(new CustomTask("a", "Read", "", null, null, false));
        storage.saveLocalData(data);
        storage.saveError = new IllegalStateException("disk full");

        interactor.execute(new DeleteCustomTaskInputData("a"));

        assertEquals(List.of("Couldn't delete the task: disk full"), errors);
        assertEquals(List.of("failed"), events);
    }
}
