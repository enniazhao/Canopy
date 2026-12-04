package csc207.g2.entities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PomodoroSessionTest {

    @ParameterizedTest
    @EnumSource(PomodoroMode.class)
    void completingLastSecondLoadsNextDurationBeforeRestart(PomodoroMode mode) {
        PomodoroSession session = new PomodoroSession(1, 1);
        session.switchMode(mode);
        session.start();

        assertEquals(Optional.of(mode), session.tick());
        assertEquals(mode.next(), session.getMode());
        assertEquals(1, session.getRemainingSeconds());
        assertTrue(session.isAtFullDuration());
        assertFalse(session.isRunning());
        assertEquals(mode == PomodoroMode.WORK ? 1 : 0, session.getCompletedWorkSessions());

        assertEquals(Optional.empty(), session.tick());
        assertEquals(1, session.getRemainingSeconds());
        session.start();
        assertTrue(session.isRunning());
        assertEquals(1, session.getRemainingSeconds());
        assertEquals(Optional.of(mode.next()), session.tick());
        assertEquals(mode, session.getMode());
        assertEquals(1, session.getRemainingSeconds());
        assertEquals(1, session.getCompletedWorkSessions());
    }

    @Test
    void nullFocusRequestLeavesSessionUnboundOrPreservesExistingFocus() {
        PomodoroSession session = new PomodoroSession();
        assertFalse(session.focusTaskIfUnboundOrIdle(null));
        assertNull(session.getFocusedTask());

        PomodoroTaskFocus task = new PomodoroTaskFocus("1", "Read Chapter 3", null);
        session.focusTask(task);
        assertFalse(session.focusTaskIfUnboundOrIdle(null));
        assertSame(task, session.getFocusedTask());
    }

    @Test
    void equalFocusRequestPreservesExistingFocusWhileIdle() {
        PomodoroSession session = new PomodoroSession();
        PomodoroTaskFocus task = new PomodoroTaskFocus("1", "Read Chapter 3", null);
        session.focusTask(task);

        assertFalse(session.focusTaskIfUnboundOrIdle(
                new PomodoroTaskFocus("1", "Read Chapter 3", null)));
        assertSame(task, session.getFocusedTask());
    }

    @Test
    void initializesWithStandard25MinuteWorkAnd5MinuteBreak() {
        PomodoroSession session = new PomodoroSession();

        assertEquals(PomodoroMode.WORK, session.getMode());
        assertEquals(25 * 60, session.getRemainingSeconds());
        assertEquals(25 * 60, session.getTotalSecondsForCurrentMode());
        assertEquals(5 * 60, session.durationFor(PomodoroMode.BREAK));
        assertFalse(session.isRunning());
        assertEquals(0, session.getCompletedWorkSessions());
        assertNull(session.getFocusedTask());
        assertTrue(session.isAtFullDuration());
    }

    @Test
    void rejectsNonPositiveDurations() {
        assertThrows(IllegalArgumentException.class, () -> new PomodoroSession(0, 300));
        assertThrows(IllegalArgumentException.class, () -> new PomodoroSession(1500, -1));
    }

    @Test
    void tickDoesNothingWhilePausedAndCountsDownWhileRunning() {
        PomodoroSession session = new PomodoroSession(10, 5);

        assertEquals(Optional.empty(), session.tick());
        assertEquals(10, session.getRemainingSeconds());

        session.start();
        assertTrue(session.isRunning());
        assertEquals(Optional.empty(), session.tick());
        assertEquals(9, session.getRemainingSeconds());
        assertFalse(session.isAtFullDuration());

        session.pause();
        assertFalse(session.isRunning());
        assertEquals(Optional.empty(), session.tick());
        assertEquals(9, session.getRemainingSeconds());
    }

    @Test
    void resetStopsTimerAndRestoresCurrentModeDurationWithoutLosingSessionsOrTask() {
        PomodoroSession session = new PomodoroSession(2, 3);
        PomodoroTaskFocus task = new PomodoroTaskFocus("t1", "Finish essay", "ENG100");
        session.focusTask(task);

        // Complete one work session so completedWorkSessions == 1 and mode == BREAK.
        session.start();
        session.tick();
        assertEquals(Optional.of(PomodoroMode.WORK), session.tick());
        assertEquals(PomodoroMode.BREAK, session.getMode());
        assertEquals(1, session.getCompletedWorkSessions());

        // Start break, tick once, then reset.
        session.start();
        session.tick();
        assertEquals(2, session.getRemainingSeconds());

        session.reset();
        assertFalse(session.isRunning());
        assertEquals(PomodoroMode.BREAK, session.getMode());
        assertEquals(3, session.getRemainingSeconds());
        assertEquals(1, session.getCompletedWorkSessions());
        assertEquals(task, session.getFocusedTask());
    }

    @Test
    void completingWorkIncrementsCountAndTransitionsToBreakAndCompletingBreakReturnsToWork() {
        PomodoroSession session = new PomodoroSession(2, 2);

        session.start();
        assertEquals(Optional.empty(), session.tick());
        assertEquals(Optional.of(PomodoroMode.WORK), session.tick());

        assertFalse(session.isRunning());
        assertEquals(1, session.getCompletedWorkSessions());
        assertEquals(PomodoroMode.BREAK, session.getMode());
        assertEquals(2, session.getRemainingSeconds());

        session.start();
        assertEquals(Optional.empty(), session.tick());
        assertEquals(Optional.of(PomodoroMode.BREAK), session.tick());

        assertFalse(session.isRunning());
        assertEquals(1, session.getCompletedWorkSessions());
        assertEquals(PomodoroMode.WORK, session.getMode());
        assertEquals(2, session.getRemainingSeconds());
    }

    @Test
    void switchModeStopsTimerAndResetsDurationForSelectedMode() {
        PomodoroSession session = new PomodoroSession(1500, 300);
        session.start();
        session.tick();

        session.switchMode(PomodoroMode.BREAK);
        assertFalse(session.isRunning());
        assertEquals(PomodoroMode.BREAK, session.getMode());
        assertEquals(300, session.getRemainingSeconds());

        session.switchMode(PomodoroMode.WORK);
        assertEquals(PomodoroMode.WORK, session.getMode());
        assertEquals(1500, session.getRemainingSeconds());
    }

    @Test
    void nullModeSwitchPreservesRunningCountdown() {
        PomodoroSession session = new PomodoroSession(10, 5);
        session.start();
        session.tick();

        session.switchMode(null);

        assertEquals(PomodoroMode.WORK, session.getMode());
        assertEquals(9, session.getRemainingSeconds());
        assertTrue(session.isRunning());
    }

    @Test
    void focusTaskIfUnboundOrIdleFollowsWhenIdleOrUnboundAndPreservesActiveSession() {
        PomodoroSession session = new PomodoroSession(10, 5);
        PomodoroTaskFocus first = new PomodoroTaskFocus("1", "Problem Set 1", "CSC207");
        PomodoroTaskFocus second = new PomodoroTaskFocus("2", "Problem Set 2", "MAT223");

        // Idle: follows selection freely.
        assertTrue(session.focusTaskIfUnboundOrIdle(first));
        assertEquals(first, session.getFocusedTask());
        assertTrue(session.focusTaskIfUnboundOrIdle(second));
        assertEquals(second, session.getFocusedTask());

        // Running: ignores passive selection change.
        session.start();
        session.tick();
        assertFalse(session.focusTaskIfUnboundOrIdle(first));
        assertEquals(second, session.getFocusedTask());

        // Paused mid-session: still preserves active task.
        session.pause();
        assertFalse(session.focusTaskIfUnboundOrIdle(first));
        assertEquals(second, session.getFocusedTask());

        // Explicit focus overrides even mid-session.
        session.focusTask(first);
        assertEquals(first, session.getFocusedTask());

        // Reset back to full duration while paused: follows selection again.
        session.reset();
        assertTrue(session.focusTaskIfUnboundOrIdle(second));
        assertEquals(second, session.getFocusedTask());
    }

    @Test
    void focusTaskIfUnboundOrIdleAttachesWhenRunningWithNoTaskYet() {
        PomodoroSession session = new PomodoroSession(10, 5);
        PomodoroTaskFocus first = new PomodoroTaskFocus("1", "Read Chapter 3", null);

        session.start();
        session.tick();
        assertTrue(session.focusTaskIfUnboundOrIdle(first));
        assertEquals(first, session.getFocusedTask());
    }

    @Test
    void clearFocusedTaskIfMatchesOnlyClearsMatchingTaskId() {
        PomodoroSession session = new PomodoroSession();
        session.focusTask(new PomodoroTaskFocus("abc", "Buy notebook", null));

        assertFalse(session.clearFocusedTaskIfMatches("other"));
        assertEquals("abc", session.getFocusedTask().taskId());

        assertTrue(session.clearFocusedTaskIfMatches("abc"));
        assertNull(session.getFocusedTask());
    }

    @Test
    void adjustsDurationInFiveMinuteStepsWithinLimits() {
        PomodoroSession session = new PomodoroSession();

        assertTrue(session.adjustDuration(PomodoroMode.WORK, 300));
        assertEquals(30 * 60, session.durationFor(PomodoroMode.WORK));

        assertFalse(session.adjustDuration(PomodoroMode.BREAK, -300)); // already at the 5-minute minimum
        assertEquals(5 * 60, session.durationFor(PomodoroMode.BREAK));

        for (int i = 0; i < 30; i++) {
            session.adjustDuration(PomodoroMode.WORK, 300);
        }
        assertEquals(120 * 60, session.durationFor(PomodoroMode.WORK));
    }

    @Test
    void adjustingTheCurrentModeUpdatesTheIdleCountdown() {
        PomodoroSession session = new PomodoroSession();

        session.adjustDuration(PomodoroMode.WORK, 300);

        assertEquals(30 * 60, session.getRemainingSeconds());
    }

    @Test
    void adjustingTheOtherModeLeavesTheCountdownAlone() {
        PomodoroSession session = new PomodoroSession();

        session.adjustDuration(PomodoroMode.BREAK, 300);

        assertEquals(25 * 60, session.getRemainingSeconds());
    }

    @Test
    void cannotAdjustTheCurrentModeAfterItHasStartedButCanAdjustTheOther() {
        PomodoroSession session = new PomodoroSession();
        session.start();
        assertFalse(session.adjustDuration(PomodoroMode.WORK, 300)); // running

        session.tick();
        session.pause();
        int remaining = session.getRemainingSeconds();
        assertFalse(session.adjustDuration(PomodoroMode.WORK, 300)); // partway through the countdown
        assertEquals(remaining, session.getRemainingSeconds());
        assertTrue(session.adjustDuration(PomodoroMode.BREAK, 300)); // the other mode is still adjustable

        session.reset();
        assertTrue(session.adjustDuration(PomodoroMode.WORK, 300)); // fresh again
    }
}
