package csc207.g2.usecase.pomodoro;

import csc207.g2.entities.PomodoroSession;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PomodoroInteractorTest {

    private static final class FakePomodoroTicker implements PomodoroTicker {
        private Runnable callback;
        private boolean running;
        private int startCount;
        private int stopCount;

        @Override
        public void start(Runnable onTick) {
            this.callback = onTick;
            this.running = true;
            this.startCount++;
        }

        @Override
        public void stop() {
            this.running = false;
            this.stopCount++;
        }

        void fireTick() {
            if (running && callback != null) {
                callback.run();
            }
        }
    }

    private final FakePomodoroTicker ticker = new FakePomodoroTicker();
    private final List<PomodoroOutputData> presented = new ArrayList<>();
    private final PomodoroOutputBoundary presenter = presented::add;

    private PomodoroOutputData latest() {
        return presented.get(presented.size() - 1);
    }

    @Test
    void startPauseToggleAndResetControlTickerAndState() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(5, 3), ticker, presenter);

        interactor.toggleStartPause();
        assertTrue(ticker.running);
        assertTrue(latest().running());
        assertEquals(5, latest().remainingSeconds());

        ticker.fireTick();
        assertEquals(4, latest().remainingSeconds());
        assertNull(latest().completedPhase());

        interactor.toggleStartPause();
        assertFalse(ticker.running);
        assertFalse(latest().running());
        assertEquals(4, latest().remainingSeconds());

        interactor.reset();
        assertFalse(ticker.running);
        assertEquals(5, latest().remainingSeconds());
    }

    @Test
    void completingWorkAndBreakEmitsCompletionPhaseAndStopsTicker() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(2, 1), ticker, presenter);
        interactor.selectTask(new PomodoroSelectTaskInputData("101", "Lab 5", "CSC207", true));

        interactor.start();
        ticker.fireTick();
        assertNull(latest().completedPhase());
        assertEquals(1, latest().remainingSeconds());

        ticker.fireTick();
        assertFalse(ticker.running);
        assertEquals(PomodoroPhase.WORK, latest().completedPhase());
        assertEquals(PomodoroPhase.BREAK, latest().phase());
        assertEquals(1, latest().remainingSeconds());
        assertEquals(1, latest().completedSessions());
        assertEquals("Lab 5", latest().focusedTaskTitle());

        interactor.start();
        ticker.fireTick();
        assertFalse(ticker.running);
        assertEquals(PomodoroPhase.BREAK, latest().completedPhase());
        assertEquals(PomodoroPhase.WORK, latest().phase());
        assertEquals(2, latest().remainingSeconds());
        assertEquals(1, latest().completedSessions());
    }

    @Test
    void switchModeStopsTickerAndResetsToChosenPhase() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(1500, 300), ticker, presenter);

        interactor.start();
        ticker.fireTick();
        assertEquals(1499, latest().remainingSeconds());

        interactor.pause();
        interactor.switchMode(new PomodoroSwitchModeInputData(PomodoroPhase.BREAK));
        assertFalse(ticker.running);
        assertEquals(PomodoroPhase.BREAK, latest().phase());
        assertEquals(300, latest().remainingSeconds());
    }

    @Test
    void selectTaskRespectsForceFlagAndHandlesDeletionAndClear() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(10, 5), ticker, presenter);

        interactor.selectTask(new PomodoroSelectTaskInputData("a1", "Assignment 1", "CSC207", false));
        assertEquals("a1", latest().focusedTaskId());

        interactor.start();
        ticker.fireTick();
        int countBefore = presented.size();

        // Passive selection while running should not switch away from the active task.
        interactor.selectTask(new PomodoroSelectTaskInputData("a2", "Assignment 2", "MAT223", false));
        assertEquals(countBefore, presented.size());
        assertEquals("a1", latest().focusedTaskId());

        // Forced selection explicitly switches focus.
        interactor.selectTask(new PomodoroSelectTaskInputData("a2", "Assignment 2", "MAT223", true));
        assertEquals("a2", latest().focusedTaskId());
        assertEquals("MAT223", latest().focusedCourseCode());

        // Deleting an unrelated task does nothing; deleting the focused task clears it.
        interactor.clearTaskIfDeleted("a1");
        assertEquals("a2", latest().focusedTaskId());
        interactor.clearTaskIfDeleted("a2");
        assertNull(latest().focusedTaskId());

        // Re-focus and clear explicitly (logout flow).
        interactor.selectTask(new PomodoroSelectTaskInputData("a1", "Assignment 1", "CSC207", true));
        interactor.clearFocusedTask();
        assertNull(latest().focusedTaskId());
    }

    @Test
    void ignoresModeSwitchWhileRunningAndKeepsTheRealState() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(1500, 300), ticker, presenter);

        interactor.start();
        interactor.switchMode(new PomodoroSwitchModeInputData(PomodoroPhase.BREAK));

        assertTrue(ticker.running);
        assertEquals(PomodoroPhase.WORK, latest().phase());
        assertTrue(latest().running());
    }

    @Test
    void adjustDurationChangesTheLengthsReportedToThePresenter() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(), ticker, presenter);

        interactor.adjustDuration(PomodoroPhase.WORK, 5);
        assertEquals(30 * 60, latest().workSeconds());
        assertEquals(30 * 60, latest().remainingSeconds());
        assertEquals(5 * 60, latest().breakSeconds());

        interactor.adjustDuration(PomodoroPhase.BREAK, 5);
        assertEquals(10 * 60, latest().breakSeconds());
        assertEquals(30 * 60, latest().remainingSeconds());
    }

    @Test
    void adjustDurationIsIgnoredWhileRunning() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(), ticker, presenter);

        interactor.start();
        int countBefore = presented.size();
        interactor.adjustDuration(PomodoroPhase.WORK, 5);

        assertEquals(countBefore, presented.size());
        assertEquals(25 * 60, latest().workSeconds());
    }

    @Test
    void adjustDurationStopsAtTheLimits() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(), ticker, presenter);

        interactor.adjustDuration(PomodoroPhase.BREAK, -5);
        assertTrue(presented.isEmpty()); // already at the 5-minute minimum, so nothing changes

        for (int i = 0; i < 30; i++) {
            interactor.adjustDuration(PomodoroPhase.BREAK, 5);
        }
        assertEquals(120 * 60, latest().breakSeconds());
    }
}
