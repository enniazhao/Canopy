package csc207.g2.usecase.pomodoro;

/** Input boundary for controlling the Pomodoro focus timer. */
public interface PomodoroInputBoundary {

    void start();

    void pause();

    void toggleStartPause();

    void reset();

    void switchMode(PomodoroSwitchModeInputData inputData);

    void adjustDuration(PomodoroPhase phase, int deltaMinutes);

    void selectTask(PomodoroSelectTaskInputData inputData);

    void clearTaskIfDeleted(String taskId);

    void clearFocusedTask();

    void publishCurrentState();
}
