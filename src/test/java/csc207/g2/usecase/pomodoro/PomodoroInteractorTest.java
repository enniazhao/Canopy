package csc207.g2.usecase.pomodoro;

import csc207.g2.entities.PomodoroSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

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

        Runnable queueTick() {
            // Capture a callback already scheduled for delivery, even if stop() runs first.
            return callback;
        }
    }

    private final FakePomodoroTicker ticker = new FakePomodoroTicker();
    private final List<PomodoroOutputData> presented = new ArrayList<>();
    private final PomodoroOutputBoundary presenter = presented::add;

    private PomodoroOutputData latest() {
        return presented.get(presented.size() - 1);
    }

    @Test
    void defaultConstructorPublishesStandardIdleSession() {
        PomodoroInteractor interactor = new PomodoroInteractor(ticker, presenter);

        interactor.publishCurrentState();

        assertEquals(new PomodoroOutputData(PomodoroPhase.WORK, 25 * 60, 25 * 60,
                25 * 60, 5 * 60, false, 0, null, null, null, null), latest());
        assertFalse(ticker.running);
        assertEquals(0, ticker.startCount);
    }

    @Test
    void queuedTickAfterPauseStopsTickerWithoutAdvancingOrPublishing() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(5, 3), ticker, presenter);
        interactor.start();
        ticker.fireTick();
        Runnable queuedTick = ticker.queueTick();
        interactor.pause();
        assertEquals(1, ticker.stopCount);
        int presentationCount = presented.size();

        queuedTick.run();

        assertEquals(2, ticker.stopCount);
        assertFalse(ticker.running);
        assertEquals(presentationCount, presented.size());
        interactor.publishCurrentState();
        assertFalse(latest().running());
        assertEquals(4, latest().remainingSeconds());
        assertEquals(PomodoroPhase.WORK, latest().phase());
        assertEquals(0, latest().completedSessions());
        assertNull(latest().completedPhase());

        interactor.start();
        ticker.fireTick();
        assertTrue(latest().running());
        assertEquals(3, latest().remainingSeconds());
    }

    @Test
    void startingAnAlreadyRunningTimerDoesNotRestartOrPublish() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(5, 3), ticker, presenter);
        interactor.start();
        ticker.fireTick();
        int presentationCount = presented.size();

        interactor.start();

        assertEquals(1, ticker.startCount);
        assertEquals(presentationCount, presented.size());
        assertTrue(ticker.running);
        interactor.publishCurrentState();
        assertTrue(latest().running());
        assertEquals(4, latest().remainingSeconds());
    }

    @Test
    void pausingAnAlreadyPausedTimerDoesNotStopAgainOrPublish() {
        PomodoroInteractor interactor = new PomodoroInteractor(new PomodoroSession(5, 3), ticker, presenter);
        interactor.start();
        ticker.fireTick();
        interactor.pause();
        int presentationCount = presented.size();

        interactor.pause();

        assertEquals(1, ticker.stopCount);
        assertEquals(presentationCount, presented.size());
        assertFalse(ticker.running);
        interactor.publishCurrentState();
        assertFalse(latest().running());
        assertEquals(4, latest().remainingSeconds());
    }

    @Test
    void missingModeAndDurationPhaseLeaveStateUnchanged() {
        PomodoroInteractor interactor = new PomodoroInteractor(ticker, presenter);
        interactor.publishCurrentState();
        PomodoroOutputData initial = latest();

        interactor.switchMode(null);
        interactor.switchMode(new PomodoroSwitchModeInputData(null));
        interactor.adjustDuration(null, 5);

        assertEquals(1, presented.size());
        assertEquals(0, ticker.stopCount);
        interactor.publishCurrentState();
        assertEquals(initial, latest());
    }

    @ParameterizedTest
    @MethodSource("invalidTaskSelections")
    void invalidTaskSelectionPreservesExistingFocus(PomodoroSelectTaskInputData input) {
        PomodoroInteractor interactor = new PomodoroInteractor(ticker, presenter);
        interactor.selectTask(new PomodoroSelectTaskInputData("1", "Essay", "ENG100", true));
        PomodoroOutputData initial = latest();

        interactor.selectTask(input);

        assertEquals(1, presented.size());
        interactor.publishCurrentState();
        assertEquals(initial, latest());
    }

    private static Stream<PomodoroSelectTaskInputData> invalidTaskSelections() {
        return Stream.of(
                null,
                new PomodoroSelectTaskInputData(null, "Valid title", null, true),
                new PomodoroSelectTaskInputData(" \t", "Valid title", null, true),
                new PomodoroSelectTaskInputData("valid-id", null, null, true),
                new PomodoroSelectTaskInputData("valid-id", " \t", null, true));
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
