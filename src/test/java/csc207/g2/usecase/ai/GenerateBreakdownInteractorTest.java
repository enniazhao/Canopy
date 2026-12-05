package csc207.g2.usecase.ai;

import csc207.g2.entities.Assignment;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.StudyBreakdown;
import csc207.g2.entities.StudySubtask;
import csc207.g2.usecase.ConfigLoader;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenerateBreakdownInteractorTest {

    @Test
    void returnsStructuredBreakdownFromFakeLlmService() {
        AtomicReference<Assignment> capturedAssignment = new AtomicReference<>();
        LlmServiceInterface fakeLlm = assignment -> {
            capturedAssignment.set(assignment);
            return new StudyBreakdown(
                    "Split the project into design, implementation, and tests.",
                    150,
                    List.of(
                            new StudySubtask("Review rubric", "Highlight key requirements.", 30),
                            new StudySubtask("Implement core classes", "Follow Clean Architecture.", 90),
                            new StudySubtask("Write unit tests", "Cover happy and error paths.", 30)));
        };

        RecordingPresenter presenter = new RecordingPresenter();
        GenerateBreakdownInteractor interactor = new GenerateBreakdownInteractor(
                presenter, fakeLlm, configWithKey("sk-or-v1-test-key"));

        interactor.execute(new GenerateBreakdownInputData(
                "Final Project", "CSC207", "<p>Build a Swing app</p>", "2026-12-07", 100.0, 20.0));

        assertNull(presenter.error);
        assertNotNull(presenter.output);
        assertEquals("Final Project", presenter.output.assignmentTitle());
        assertEquals("CSC207", presenter.output.courseCode());
        assertEquals("2026-12-07", presenter.output.dueDate());
        assertEquals("Split the project into design, implementation, and tests.", presenter.output.summary());
        assertEquals(150, presenter.output.totalEstimatedMinutes());
        assertEquals(3, presenter.output.subtasks().size());
        assertEquals("Review rubric", presenter.output.subtasks().getFirst().title());

        assertNotNull(capturedAssignment.get());
        assertEquals("Final Project", capturedAssignment.get().getName());
        assertEquals(100f, capturedAssignment.get().getPoints());
        assertEquals(20f, capturedAssignment.get().getGroupWeight());
    }

    @Test
    void failsGracefullyWhenNoOpenRouterApiKeyIsConfigured() {
        AtomicBoolean called = new AtomicBoolean(false);
        LlmServiceInterface fakeLlm = assignment -> {
            called.set(true);
            return new StudyBreakdown("summary", 30, List.of(new StudySubtask("Step", "", 30)));
        };

        RecordingPresenter presenter = new RecordingPresenter();
        GenerateBreakdownInteractor interactor = new GenerateBreakdownInteractor(
                presenter, fakeLlm, configWithKey("   "));

        interactor.execute(new GenerateBreakdownInputData("Quiz 5", "MAT223", "", null, null, 0));

        assertFalse(called.get(), "LLM service must not be called when API key is missing");
        assertNull(presenter.output);
        assertEquals(GenerateBreakdownInteractor.MISSING_API_KEY_MESSAGE, presenter.error);
    }

    @Test
    void rejectsBlankAssignmentTitleWithoutCallingLlm() {
        AtomicBoolean called = new AtomicBoolean(false);
        LlmServiceInterface fakeLlm = assignment -> {
            called.set(true);
            return null;
        };

        RecordingPresenter presenter = new RecordingPresenter();
        new GenerateBreakdownInteractor(presenter, fakeLlm, configWithKey("sk-or-v1-key"))
                .execute(new GenerateBreakdownInputData("   ", "CSC207", "", null, null, 0));

        assertFalse(called.get());
        assertNull(presenter.output);
        assertNotNull(presenter.error);
    }

    @Test
    void reportsFriendlyMessageWhenLlmServiceThrows() {
        LlmServiceInterface failingLlm = assignment -> {
            throw new LlmServiceException("OpenRouter rejected your API key.");
        };

        RecordingPresenter presenter = new RecordingPresenter();
        new GenerateBreakdownInteractor(presenter, failingLlm, configWithKey("sk-or-v1-bad"))
                .execute(new GenerateBreakdownInputData("Lab 3", "CSC207", "Write parser", null, 10.0, 5.0));

        assertNull(presenter.output);
        assertEquals("OpenRouter rejected your API key.", presenter.error);
    }

    @Test
    void filtersBlankSubtasksAndFailsIfNoneRemain() {
        LlmServiceInterface emptyStepsLlm = assignment -> new StudyBreakdown(
                "Summary", 0, List.of(new StudySubtask("   ", "ignored", 10)));

        RecordingPresenter presenter = new RecordingPresenter();
        new GenerateBreakdownInteractor(presenter, emptyStepsLlm, configWithKey("sk-or-v1-key"))
                .execute(new GenerateBreakdownInputData("Essay", "ENG100", "", null, null, 0));

        assertNull(presenter.output);
        assertTrue(presenter.error.contains("didn't suggest any study steps"));
    }

    @Test
    void computesTotalEffortFromSubtasksWhenSummaryTotalMissing() {
        LlmServiceInterface fakeLlm = assignment -> new StudyBreakdown(
                "Plan",
                0,
                List.of(
                        new StudySubtask("Read notes", "", 25),
                        new StudySubtask("Solve practice problems", "", 45)));

        RecordingPresenter presenter = new RecordingPresenter();
        new GenerateBreakdownInteractor(presenter, fakeLlm, configWithKey("sk-or-v1-key"))
                .execute(new GenerateBreakdownInputData("Problem Set", "MAT223", "", null, null, 0));

        assertNull(presenter.error);
        assertEquals(70, presenter.output.totalEstimatedMinutes());
    }

    private static ConfigLoader configWithKey(String key) {
        return () -> {
            Configuration config = new Configuration();
            config.setOpenRouterApiKey(key);
            return config;
        };
    }

    private static final class RecordingPresenter implements GenerateBreakdownOutputBoundary {
        private GenerateBreakdownOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(GenerateBreakdownOutputData outputData) {
            this.output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }
}
