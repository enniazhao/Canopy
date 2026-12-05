package csc207.g2.usecase.tasks;

import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToggleCompletionInteractorTest {

    private final InMemoryLocalTasks storage = new InMemoryLocalTasks();
    private final List<Boolean> results = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private final ToggleCompletionInteractor interactor = new ToggleCompletionInteractor(
            new ToggleCompletionOutputBoundary() {
                @Override
                public void prepareSuccessView(ToggleCompletionOutputData outputData) {
                    results.add(outputData.completed());
                }

                @Override
                public void prepareFailView(String errorMessage) {
                    errors.add(errorMessage);
                }
            }, storage);

    @Test
    void togglesACanvasAssignmentOnAndOff() {
        interactor.execute(new ToggleCompletionInputData("42", true));
        assertEquals(Set.of(42), storage.loadLocalData().getCompletedAssignmentIds());

        interactor.execute(new ToggleCompletionInputData("42", true));
        assertTrue(storage.loadLocalData().getCompletedAssignmentIds().isEmpty());
        assertTrue(storage.loadLocalData().getReopenedAssignmentIds().isEmpty());
        assertEquals(List.of(true, false), results);
    }

    @Test
    void explicitReopenRemovesLocalCompletionAndSavesOverride() {
        interactor.execute(new ToggleCompletionInputData("42", true));
        interactor.execute(new ToggleCompletionInputData("42", true, true));

        LocalTaskData saved = storage.loadLocalData();
        assertTrue(saved.getCompletedAssignmentIds().isEmpty());
        assertEquals(Set.of(42), saved.getReopenedAssignmentIds());
        assertEquals(List.of(true, false), results);
    }

    @Test
    void completingAReopenedAssignmentClearsTheOverride() {
        interactor.execute(new ToggleCompletionInputData("42", true, true));
        assertEquals(Set.of(42), storage.loadLocalData().getReopenedAssignmentIds());

        interactor.execute(new ToggleCompletionInputData("42", true));

        LocalTaskData saved = storage.loadLocalData();
        assertTrue(saved.getReopenedAssignmentIds().isEmpty());
        assertEquals(Set.of(42), saved.getCompletedAssignmentIds());
        assertEquals(List.of(false, true), results);
    }

    @Test
    void togglesACustomTask() {
        LocalTaskData data = new LocalTaskData();
        data.getCustomTasks().add(new CustomTask("a", "Read", "", null, null, false));
        storage.saveLocalData(data);

        interactor.execute(new ToggleCompletionInputData("a", false));

        assertTrue(storage.loadLocalData().getCustomTasks().get(0).isCompleted());
        assertEquals(List.of(true), results);
    }

    @Test
    void reportsAMissingCustomTask() {
        interactor.execute(new ToggleCompletionInputData("missing", false));

        assertEquals(1, errors.size());
        assertEquals(0, storage.saves);
    }

    @Test
    void reportsSaveFailureWithoutCallingSuccess() {
        storage.saveError = new IllegalStateException("disk full");

        interactor.execute(new ToggleCompletionInputData("42", true));

        assertEquals(List.of("Couldn't update the task: disk full"), errors);
        assertTrue(results.isEmpty());
        assertEquals(0, storage.saves);
    }
}
