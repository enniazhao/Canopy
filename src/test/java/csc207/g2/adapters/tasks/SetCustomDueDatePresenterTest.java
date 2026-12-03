package csc207.g2.adapters.tasks;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.tasks.SetCustomDueDateOutputData;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SetCustomDueDatePresenterTest {

    private static final LocalDateTime CANVAS = LocalDateTime.of(2026, 12, 4, 23, 59);
    private static final LocalDateTime MINE = LocalDateTime.of(2026, 12, 2, 9, 30);

    private final DashboardViewModel viewModel = new DashboardViewModel();
    private final SetCustomDueDatePresenter presenter = new SetCustomDueDatePresenter(viewModel);

    private void rows(TaskRowData... rows) {
        viewModel.setTaskRows(List.of(rows));
    }

    @Test
    void aCanvasTaskGetsTheStudentsDateAndKeepsTheCanvasOne() {
        rows(new TaskRowData("10", "Lab", "CSC207", CANVAS, 5, false, false, false, true, null, null, null));

        presenter.prepareSuccessView(new SetCustomDueDateOutputData("10", MINE));

        TaskRowData row = viewModel.getTaskRows().get(0);
        assertEquals(MINE, row.dueAt());
        assertTrue(row.customDate());
        assertEquals(CANVAS, row.originalDueAt());
    }

    @Test
    void changingTheDateAgainStillRemembersTheCanvasDate() {
        rows(new TaskRowData("10", "Lab", "CSC207", CANVAS, 5, false, false, false, true, null, null, null));
        presenter.prepareSuccessView(new SetCustomDueDateOutputData("10", MINE));

        presenter.prepareSuccessView(new SetCustomDueDateOutputData("10", MINE.plusDays(1)));

        TaskRowData row = viewModel.getTaskRows().get(0);
        assertEquals(MINE.plusDays(1), row.dueAt());
        assertEquals(CANVAS, row.originalDueAt());
    }

    @Test
    void clearingTheDateGoesBackToTheCanvasDate() {
        rows(new TaskRowData("10", "Lab", "CSC207", CANVAS, 5, false, false, false, true, null, null, null));
        presenter.prepareSuccessView(new SetCustomDueDateOutputData("10", MINE));

        presenter.prepareSuccessView(new SetCustomDueDateOutputData("10", null));

        TaskRowData row = viewModel.getTaskRows().get(0);
        assertEquals(CANVAS, row.dueAt());
        assertFalse(row.customDate());
    }

    @Test
    void aTaskWithNoCanvasDateCanStillGetOneAndGoBackToNone() {
        rows(new TaskRowData("10", "Lab", "CSC207", null, 5, false, false, false, true, null, null, null));

        presenter.prepareSuccessView(new SetCustomDueDateOutputData("10", MINE));
        assertEquals(MINE, viewModel.getTaskRows().get(0).dueAt());
        assertTrue(viewModel.getTaskRows().get(0).customDate());

        presenter.prepareSuccessView(new SetCustomDueDateOutputData("10", null));
        assertNull(viewModel.getTaskRows().get(0).dueAt());
        assertFalse(viewModel.getTaskRows().get(0).customDate());
    }

    @Test
    void aPersonalTaskJustGetsTheDateAtTheEndOfThatDay() {
        rows(new TaskRowData("a", "Read", null, null, 0, false, false, false, false, null, null, null));

        presenter.prepareSuccessView(new SetCustomDueDateOutputData("a", MINE));

        TaskRowData row = viewModel.getTaskRows().get(0);
        assertEquals(LocalDateTime.of(2026, 12, 2, 23, 59), row.dueAt());
        assertFalse(row.customDate());
        assertNull(row.originalDueAt());
    }

    @Test
    void otherTasksAreLeftAlone() {
        rows(new TaskRowData("10", "Lab", "CSC207", CANVAS, 5, false, false, false, true, null, null, null),
                new TaskRowData("11", "Quiz", "CSC207", CANVAS, 5, false, false, false, true, null, null, null));

        presenter.prepareSuccessView(new SetCustomDueDateOutputData("10", MINE));

        assertEquals(CANVAS, viewModel.getTaskRows().get(1).dueAt());
        assertFalse(viewModel.getTaskRows().get(1).customDate());
    }

    @Test
    void aFailureShowsTheErrorAndKeepsTheRows() {
        rows(new TaskRowData("10", "Lab", "CSC207", CANVAS, 5, false, false, false, true, null, null, null));

        presenter.prepareFailView("Couldn't change the due date: disk full");

        assertEquals("Couldn't change the due date: disk full", viewModel.getErrorMessage());
        assertEquals(CANVAS, viewModel.getTaskRows().get(0).dueAt());
    }
}