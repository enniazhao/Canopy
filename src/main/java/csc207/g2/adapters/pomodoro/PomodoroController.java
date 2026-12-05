package csc207.g2.adapters.pomodoro;

import csc207.g2.usecase.pomodoro.PomodoroInputBoundary;
import csc207.g2.usecase.pomodoro.PomodoroPhase;
import csc207.g2.usecase.pomodoro.PomodoroSelectTaskInputData;
import csc207.g2.usecase.pomodoro.PomodoroSwitchModeInputData;
import lombok.RequiredArgsConstructor;

/**
 * Translates UI interactions into Pomodoro use-case commands.
 */
@RequiredArgsConstructor
public class PomodoroController {

    private final PomodoroInputBoundary interactor;

    public void toggleStartPause() {
        interactor.toggleStartPause();
    }

    public void start() {
        interactor.start();
    }

    public void pause() {
        interactor.pause();
    }

    public void reset() {
        interactor.reset();
    }

    public void switchMode(PomodoroPhase phase) {
        interactor.switchMode(new PomodoroSwitchModeInputData(phase));
    }

    /** Moves the focus or break length by the given number of minutes (negative to shorten). */
    public void adjustDuration(PomodoroPhase phase, int deltaMinutes) {
        interactor.adjustDuration(phase, deltaMinutes);
    }

    /** Links a newly selected task automatically when the timer is idle or has no focused task yet. */
    public void followSelectedTask(String taskId, String taskTitle, String courseCode) {
        interactor.selectTask(new PomodoroSelectTaskInputData(taskId, taskTitle, courseCode, false));
    }

    /** Explicitly switches Pomodoro focus to the given task, even during an active session. */
    public void focusTask(String taskId, String taskTitle, String courseCode) {
        interactor.selectTask(new PomodoroSelectTaskInputData(taskId, taskTitle, courseCode, true));
    }

    /** Detaches the focused task if it was deleted. */
    public void clearTaskIfDeleted(String taskId) {
        interactor.clearTaskIfDeleted(taskId);
    }

    /** Stops and clears the timer cleanly (e.g., on logout). */
    public void stopAndClear() {
        interactor.reset();
        interactor.clearFocusedTask();
    }
}
