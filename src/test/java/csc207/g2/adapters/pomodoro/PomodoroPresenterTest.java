package csc207.g2.adapters.pomodoro;

import csc207.g2.usecase.pomodoro.PomodoroOutputData;
import csc207.g2.usecase.pomodoro.PomodoroPhase;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PomodoroPresenterTest {

    @Test
    void formatsTimerProgressTaskLabelAndSessionPluralizationWithoutNotificationOnRegularUpdates() {
        PomodoroViewModel viewModel = new PomodoroViewModel();
        PomodoroPresenter presenter = new PomodoroPresenter(viewModel);
        List<String> events = new ArrayList<>();
        viewModel.addPropertyChangeListener(evt -> events.add(evt.getPropertyName()));

        presenter.present(new PomodoroOutputData(
                PomodoroPhase.WORK, 750, 1500, 1500, 300, true, 1, "42", "Project Demo", "CSC207", null));

        PomodoroState state = viewModel.getState();
        assertEquals("12:30", state.formattedTime());
        assertEquals(0.5, state.progress(), 1e-6);
        assertTrue(state.running());
        assertEquals("1 session", state.sessionCountLabel());
        assertEquals("CSC207 \u2014 Project Demo", state.focusedTaskLabel());
        assertTrue(state.isFocusedOn("42"));
        assertNull(state.notificationMessage());
        assertEquals(List.of(PomodoroViewModel.STATE_CHANGED), events);
    }

    @Test
    void emitsNotificationEventWhenWorkOrBreakSessionCompletes() {
        PomodoroViewModel viewModel = new PomodoroViewModel();
        PomodoroPresenter presenter = new PomodoroPresenter(viewModel);
        List<String> events = new ArrayList<>();
        viewModel.addPropertyChangeListener(evt -> events.add(evt.getPropertyName()));

        presenter.present(new PomodoroOutputData(
                PomodoroPhase.BREAK, 300, 300, 1500, 300, false, 2, "c1", "Read notes", null, PomodoroPhase.WORK));

        assertEquals("05:00", viewModel.getState().formattedTime());
        assertEquals("2 sessions", viewModel.getState().sessionCountLabel());
        assertEquals("Read notes", viewModel.getState().focusedTaskLabel());
        assertTrue(viewModel.getState().workCompleted());
        assertEquals("Focus session complete for Read notes! Time for a 5-minute break.",
                viewModel.getState().notificationMessage());
        assertEquals(List.of(PomodoroViewModel.STATE_CHANGED, PomodoroViewModel.NOTIFICATION_CHANGED), events);

        events.clear();
        presenter.present(new PomodoroOutputData(
                PomodoroPhase.WORK, 1500, 1500, 1500, 300, false, 2, null, null, null, PomodoroPhase.BREAK));

        assertFalse(viewModel.getState().workCompleted());
        assertEquals("Break complete! Ready for the next focus session.",
                viewModel.getState().notificationMessage());
        assertEquals(List.of(PomodoroViewModel.STATE_CHANGED, PomodoroViewModel.NOTIFICATION_CHANGED), events);
    }
}
