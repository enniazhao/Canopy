package csc207.g2.usecase.ai;

import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddBreakdownTasksInteractorTest {

    @Test
    void savesAllSelectedSubtasksInOneBatchWithEffortNotesAndCourse() {
        InMemoryStore store = new InMemoryStore();
        RecordingPresenter presenter = new RecordingPresenter();
        AddBreakdownTasksInteractor interactor = new AddBreakdownTasksInteractor(presenter, store);

        interactor.execute(new AddBreakdownTasksInputData(
                List.of(
                        new SuggestedSubtaskData("Outline essay", "Draft thesis and 3 arguments.", 45),
                        new SuggestedSubtaskData("Write first draft", "", 90)),
                207,
                "2026-12-07T23:59:00",
                "  Final Essay  "));

        assertNull(presenter.error);
        assertNotNull(presenter.output);
        assertEquals(2, presenter.output.addedTasks().size());
        assertEquals(1, store.saveCalls);
        assertEquals(2, store.data.getCustomTasks().size());

        var first = store.data.getCustomTasks().get(0);
        assertEquals("Outline essay", first.getTitle());
        assertEquals("Estimated effort: 45 min\nDraft thesis and 3 arguments.", first.getNotes());
        assertEquals("2026-12-07", first.getDueDate());
        assertEquals(207, first.getCourseId());
        assertEquals("Final Essay", first.getParentTaskTitle());
        assertFalse(first.isCompleted());
        assertEquals("Final Essay", presenter.output.addedTasks().get(0).parentTaskTitle());

        var second = store.data.getCustomTasks().get(1);
        assertEquals("Estimated effort: 1h 30m", second.getNotes());
        assertEquals("Final Essay", second.getParentTaskTitle());
    }

    @Test
    void rejectsEmptySubtaskList() {
        InMemoryStore store = new InMemoryStore();
        RecordingPresenter presenter = new RecordingPresenter();

        new AddBreakdownTasksInteractor(presenter, store)
                .execute(new AddBreakdownTasksInputData(List.of(), null, null));

        assertNull(presenter.output);
        assertNotNull(presenter.error);
        assertEquals(0, store.saveCalls);
    }

    @Test
    void reportsStorageErrorsGracefully() {
        LocalTaskDataAccessInterface failingStore = new LocalTaskDataAccessInterface() {
            @Override
            public LocalTaskData loadLocalData() {
                return new LocalTaskData();
            }

            @Override
            public void saveLocalData(LocalTaskData data) {
                throw new IllegalStateException("disk full");
            }
        };
        RecordingPresenter presenter = new RecordingPresenter();

        new AddBreakdownTasksInteractor(presenter, failingStore)
                .execute(new AddBreakdownTasksInputData(
                        List.of(new SuggestedSubtaskData("Study chapter 4", "", 30)), null, "not-a-date"));

        assertNull(presenter.output);
        assertTrue(presenter.error.contains("disk full"));
    }

    private static final class InMemoryStore implements LocalTaskDataAccessInterface {
        private LocalTaskData data = new LocalTaskData();
        private int saveCalls;

        @Override
        public LocalTaskData loadLocalData() {
            return data;
        }

        @Override
        public void saveLocalData(LocalTaskData data) {
            this.data = data;
            this.saveCalls++;
        }
    }

    private static final class RecordingPresenter implements AddBreakdownTasksOutputBoundary {
        private AddBreakdownTasksOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(AddBreakdownTasksOutputData outputData) {
            this.output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }
}
