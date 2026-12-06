package csc207.g2.adapters.ai;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.entities.LocalTaskData;
import csc207.g2.usecase.ai.AddBreakdownTasksInteractor;
import csc207.g2.usecase.ai.GenerateBreakdownInputData;
import csc207.g2.usecase.ai.GenerateBreakdownOutputData;
import csc207.g2.usecase.ai.SuggestedSubtaskData;
import csc207.g2.usecase.tasks.LocalTaskDataAccessInterface;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class AiBreakdownAdaptersTest {

    @Test
    void generateControllerAndPresenterUpdateBreakdownViewModel() {
        AiBreakdownViewModel viewModel = new AiBreakdownViewModel();
        GenerateBreakdownPresenter presenter = new GenerateBreakdownPresenter(viewModel);
        AtomicReference<GenerateBreakdownInputData> captured = new AtomicReference<>();

        GenerateBreakdownController controller = new GenerateBreakdownController(input -> {
            captured.set(input);
            presenter.prepareSuccessView(new GenerateBreakdownOutputData(
                    input.title(),
                    input.courseCode(),
                    input.dueDate(),
                    "Work through proofs before coding.",
                    75,
                    List.of(new SuggestedSubtaskData("Review proofs", "Check induction base case.", 75))));
        });

        TaskDetailData task = new TaskDetailData(
                "12", true, "PS3", "CSC236",
                LocalDateTime.of(2026, 12, 6, 23, 59), 40.0, 10.0,
                false, false, false, "Prove termination", "https://canvas.example/12");

        controller.execute(task);

        assertEquals("2026-12-06", captured.get().dueDate());
        assertFalse(viewModel.getState().loading());
        assertNull(viewModel.getState().errorMessage());
        assertEquals("1h 15m", viewModel.getState().formattedTotalEffort());
        assertEquals(1, viewModel.getState().subtasks().size());
        assertEquals("1h 15m", viewModel.getState().subtasks().getFirst().formattedEffort());
    }

    @Test
    void addBreakdownTasksUpdatesDashboardRowsAndSavedNotice() {
        DashboardViewModel dashboard = new DashboardViewModel();
        dashboard.setCourses(List.of("CSC207"), Map.of("CSC207", 207));
        AiBreakdownViewModel breakdownViewModel = new AiBreakdownViewModel();

        LocalTaskData store = new LocalTaskData();
        LocalTaskDataAccessInterface dao = new LocalTaskDataAccessInterface() {
            @Override
            public LocalTaskData loadLocalData() {
                return store;
            }

            @Override
            public void saveLocalData(LocalTaskData data) {
            }
        };

        AddBreakdownTasksController controller = new AddBreakdownTasksController(
                new AddBreakdownTasksInteractor(
                        new AddBreakdownTasksPresenter(breakdownViewModel, dashboard), dao),
                dashboard);

        controller.execute(
                List.of(
                        new SubtaskSuggestionView("Draft UML", "Focus on DIP.", 30),
                        new SubtaskSuggestionView("Write tests", "Use fakes.", 60)),
                "CSC207",
                "2026-12-07",
                "Project Milestone");

        assertEquals(2, dashboard.getTaskRows().size());
        assertEquals("CSC207", dashboard.getTaskRows().get(0).courseCode());
        assertEquals("Draft UML", dashboard.getTaskRows().get(0).title());
        assertEquals("Project Milestone", dashboard.getTaskRows().get(0).parentTaskTitle());
        assertFalse(dashboard.getTaskRows().get(0).canvasAssignment());
        assertEquals("Added 2 subtasks as custom tasks.", breakdownViewModel.getState().savedNotice());
    }

    @Test
    void failedSaveKeepsBreakdownAndReportsSaveError() {
        DashboardViewModel dashboard = new DashboardViewModel();
        AiBreakdownViewModel breakdownViewModel = new AiBreakdownViewModel();
        List<SubtaskSuggestionView> subtasks = List.of(new SubtaskSuggestionView("Draft UML", "Focus on DIP.", 30));
        breakdownViewModel.update(AiBreakdownState.loaded(
                "Project", "CSC207", "2026-12-07", "Plan first.", 30, subtasks));

        LocalTaskDataAccessInterface failingDao = new LocalTaskDataAccessInterface() {
            @Override
            public LocalTaskData loadLocalData() {
                return new LocalTaskData();
            }

            @Override
            public void saveLocalData(LocalTaskData data) {
                throw new IllegalStateException("disk full");
            }
        };

        AddBreakdownTasksController controller = new AddBreakdownTasksController(
                new AddBreakdownTasksInteractor(
                        new AddBreakdownTasksPresenter(breakdownViewModel, dashboard), failingDao),
                dashboard);
        controller.execute(subtasks, "CSC207", "2026-12-07");

        AiBreakdownState state = breakdownViewModel.getState();
        assertEquals("Couldn't save subtasks: disk full", state.saveError());
        assertNull(state.errorMessage());
        assertNull(state.savedNotice());
        assertEquals(subtasks, state.subtasks());
        assertEquals("Plan first.", state.summary());
    }

    @Test
    void formatsEffortMinutesCleanly() {
        assertEquals("", SubtaskSuggestionView.formatMinutes(0));
        assertEquals("45 min", SubtaskSuggestionView.formatMinutes(45));
        assertEquals("2h", SubtaskSuggestionView.formatMinutes(120));
        assertEquals("1h 30m", SubtaskSuggestionView.formatMinutes(90));
    }
}
