package csc207.g2.usecase.tasks;

import csc207.g2.entities.CustomTask;
import csc207.g2.entities.LocalTaskData;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SetCustomDueDateInteractorTest {

    private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 4, 17, 0);

    private final InMemoryLocalTasks storage = new InMemoryLocalTasks();
    private final List<SetCustomDueDateOutputData> results = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private final SetCustomDueDateInteractor interactor = new SetCustomDueDateInteractor(
            new SetCustomDueDateOutputBoundary() {
                @Override
                public void prepareSuccessView(SetCustomDueDateOutputData outputData) {
                    results.add(outputData);
                }

                @Override
                public void prepareFailView(String errorMessage) {
                    errors.add(errorMessage);
                }
            }, storage);

    @Test
    void savesACustomDateForACanvasAssignment() {
        interactor.execute(new SetCustomDueDateInputData("42", true, DATE));

        assertEquals(DATE, storage.loadLocalData().getCustomDueDates().get("42"));
        assertEquals(DATE, results.get(0).customDueAt());
    }

    @Test
    void clearingTheDateRemovesIt() {
        interactor.execute(new SetCustomDueDateInputData("42", true, DATE));
        interactor.execute(new SetCustomDueDateInputData("42", true, null));

        assertTrue(storage.loadLocalData().getCustomDueDates().isEmpty());
        assertNull(results.get(1).customDueAt());
    }

    @Test
    void changingOneTaskLeavesTheOthersAlone() {
        interactor.execute(new SetCustomDueDateInputData("1", true, DATE));
        interactor.execute(new SetCustomDueDateInputData("2", true, DATE.plusDays(1)));

        assertEquals(2, storage.loadLocalData().getCustomDueDates().size());
        assertEquals(DATE, storage.loadLocalData().getCustomDueDates().get("1"));
    }

    @Test
    void setsThePersonalTasksOwnDueDate() {
        LocalTaskData data = new LocalTaskData();
        data.getCustomTasks().add(new CustomTask("a", "Read", "", "2026-12-01", null, false));
        storage.saveLocalData(data);

        interactor.execute(new SetCustomDueDateInputData("a", false, DATE));

        assertEquals("2026-12-04", storage.loadLocalData().getCustomTasks().get(0).getDueDate());
    }

    @Test
    void reportsAMissingPersonalTask() {
        interactor.execute(new SetCustomDueDateInputData("missing", false, DATE));

        assertEquals(1, errors.size());
        assertEquals(0, storage.saves);
        assertTrue(results.isEmpty());
    }

    @Test
    void reportsSaveFailureWithoutCallingSuccess() {
        storage.saveError = new IllegalStateException("disk full");

        interactor.execute(new SetCustomDueDateInputData("42", true, DATE));

        assertEquals(List.of("Couldn't change the due date: disk full"), errors);
        assertTrue(results.isEmpty());
        assertEquals(0, storage.saves);
    }
}