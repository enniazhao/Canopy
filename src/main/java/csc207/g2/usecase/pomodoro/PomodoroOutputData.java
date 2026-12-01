package csc207.g2.usecase.pomodoro;

/**
 * Snapshot produced by the Pomodoro use case for the presenter.
 *
 * @param phase             current timer phase (WORK or BREAK)
 * @param remainingSeconds  seconds left in the current phase
 * @param totalSeconds      full duration of the current phase in seconds
 * @param running           whether the timer is actively ticking
 * @param completedSessions total completed work sessions
 * @param focusedTaskId     id of the focused task, or null when none is linked
 * @param focusedTaskTitle  title of the focused task, or null when none is linked
 * @param focusedCourseCode course code of the focused task, or null for personal tasks or no task
 * @param completedPhase    the phase that just finished on this update, or null on regular updates
 */
public record PomodoroOutputData(
        PomodoroPhase phase,
        int remainingSeconds,
        int totalSeconds,
        boolean running,
        int completedSessions,
        String focusedTaskId,
        String focusedTaskTitle,
        String focusedCourseCode,
        PomodoroPhase completedPhase) {
}
