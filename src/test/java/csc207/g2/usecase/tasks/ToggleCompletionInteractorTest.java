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
        assertEquals(List.of(true, false), results);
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
}
