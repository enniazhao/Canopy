package csc207.g2.entities;

import java.util.Optional;

/**
 * Core domain entity managing Pomodoro countdown state, work/break transitions,
 * completed work session count, and the currently focused task.
 */
public class PomodoroSession {

    public static final int DEFAULT_WORK_SECONDS = PomodoroMode.WORK.getDefaultDurationSeconds();
    public static final int DEFAULT_BREAK_SECONDS = PomodoroMode.BREAK.getDefaultDurationSeconds();
    public static final int ADJUST_STEP_SECONDS = 5 * 60;
    public static final int MIN_DURATION_SECONDS = 5 * 60;
    public static final int MAX_DURATION_SECONDS = 120 * 60;

    private int workDurationSeconds;
    private int breakDurationSeconds;

    private PomodoroMode mode;
    private int remainingSeconds;
    private boolean running;
    private int completedWorkSessions;
    private PomodoroTaskFocus focusedTask;

    /** Creates a standard 25-minute work / 5-minute break Pomodoro session. */
    public PomodoroSession() {
        this(DEFAULT_WORK_SECONDS, DEFAULT_BREAK_SECONDS);
    }

    /** Creates a Pomodoro session with custom positive work and break durations in seconds. */
    public PomodoroSession(int workDurationSeconds, int breakDurationSeconds) {
        if (workDurationSeconds <= 0 || breakDurationSeconds <= 0) {
            throw new IllegalArgumentException("Work and break durations must be positive.");
        }
        this.workDurationSeconds = workDurationSeconds;
        this.breakDurationSeconds = breakDurationSeconds;
        this.mode = PomodoroMode.WORK;
        this.remainingSeconds = workDurationSeconds;
        this.running = false;
        this.completedWorkSessions = 0;
    }

    public PomodoroMode getMode() {
        return mode;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public int getTotalSecondsForCurrentMode() {
        return durationFor(mode);
    }

    public boolean isRunning() {
        return running;
    }

    public int getCompletedWorkSessions() {
        return completedWorkSessions;
    }

    public PomodoroTaskFocus getFocusedTask() {
        return focusedTask;
    }

    public int durationFor(PomodoroMode targetMode) {
        return targetMode == PomodoroMode.BREAK ? breakDurationSeconds : workDurationSeconds;
    }

    /**
     * Moves the work or break length by {@code deltaSeconds}, keeping it between 5 and 120 minutes.
     * Does nothing while the timer is running, or while the current mode is partway through its countdown.
     * idle at its full duration, the countdown shows the new length straight away.
     *
     * @return true if the length changed
     */
    public boolean adjustDuration(PomodoroMode targetMode, int deltaSeconds) {
        if (targetMode == null || running || (targetMode == mode && !isAtFullDuration())) {
            return false;
        }
        int old = durationFor(targetMode);
        int updated = Math.max(MIN_DURATION_SECONDS, Math.min(MAX_DURATION_SECONDS, old + deltaSeconds));
        if (updated == old) {
            return false;
        }
        boolean showingFullTime = targetMode == mode && isAtFullDuration();
        if (targetMode == PomodoroMode.BREAK) {
            breakDurationSeconds = updated;
        } else {
            workDurationSeconds = updated;
        }
        if (showingFullTime) {
            remainingSeconds = updated;
        }
        return true;
    }

    public boolean isAtFullDuration() {
        return remainingSeconds == durationFor(mode);
    }

    /** Starts or resumes the countdown for the current mode. */
    public void start() {
        if (remainingSeconds <= 0) {
            remainingSeconds = durationFor(mode);
        }
        running = true;
    }

    /** Pauses the countdown without resetting the remaining time. */
    public void pause() {
        running = false;
    }

    /** Stops the timer and restores the full duration of the current mode. */
    public void reset() {
        running = false;
        remainingSeconds = durationFor(mode);
    }

    /** Switches to the target mode, stops the timer, and resets the countdown to that mode's full duration. */
    public void switchMode(PomodoroMode targetMode) {
        if (targetMode == null) {
            return;
        }
        mode = targetMode;
        running = false;
        remainingSeconds = durationFor(targetMode);
    }

    /** Explicitly links the session to the given task (or clears it when null). */
    public void focusTask(PomodoroTaskFocus task) {
        this.focusedTask = task;
    }

    /**
     * Links the given task only if no task is currently focused or the timer is idle at full duration,
     * so browsing other tasks mid-session does not hijack an in-progress focus block.
     *
     * @return true if the focused task changed
     */
    public boolean focusTaskIfUnboundOrIdle(PomodoroTaskFocus task) {
        if (task == null) {
            return false;
        }
        if (focusedTask != null && (running || !isAtFullDuration())) {
            return false;
        }
        if (task.equals(focusedTask)) {
            return false;
        }
        this.focusedTask = task;
        return true;
    }

    /** Clears the focused task if its id matches {@code taskId}. */
    public boolean clearFocusedTaskIfMatches(String taskId) {
        if (taskId == null || focusedTask == null || !taskId.equals(focusedTask.taskId())) {
            return false;
        }
        this.focusedTask = null;
        return true;
    }

    /**
     * Advances the countdown by one second when running.
     * When the countdown reaches zero, stops the timer, increments {@code completedWorkSessions}
     * if a work session finished, switches to the next mode ready to start, and returns the completed mode.
     *
     * @return the mode that just completed, or empty if the timer is still running or paused
     */
    public Optional<PomodoroMode> tick() {
        if (!running) {
            return Optional.empty();
        }
        remainingSeconds = Math.max(0, remainingSeconds - 1);
        if (remainingSeconds > 0) {
            return Optional.empty();
        }

        PomodoroMode completedMode = mode;
        if (completedMode == PomodoroMode.WORK) {
            completedWorkSessions++;
        }
        running = false;
        mode = completedMode.next();
        remainingSeconds = durationFor(mode);
        return Optional.of(completedMode);
    }
}
