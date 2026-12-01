package csc207.g2.adapters.pomodoro;

import csc207.g2.usecase.pomodoro.PomodoroPhase;

/**
 * Immutable presentation state for the Pomodoro focus timer.
 */
public record PomodoroState(
        PomodoroPhase phase,
        int workMinutes,
        int breakMinutes,
        String formattedTime,
        double progress,
        boolean running,
        int completedSessions,
        String sessionCountLabel,
        String focusedTaskId,
        String focusedTaskLabel,
        String notificationMessage,
        boolean workCompleted) {

    public static PomodoroState initial() {
        return new PomodoroState(
                PomodoroPhase.WORK,
                25,
                5,
                "25:00",
                0.0,
                false,
                0,
                "0 sessions",
                null,
                null,
                null,
                false);
    }

    public boolean hasFocusedTask() {
        return focusedTaskId != null && !focusedTaskId.isBlank();
    }

    public boolean isFocusedOn(String taskId) {
        return taskId != null && taskId.equals(focusedTaskId);
    }
}