package csc207.g2.usecase.pomodoro;

/** Output boundary for presenting Pomodoro timer state updates and session completion events. */
public interface PomodoroOutputBoundary {

    void present(PomodoroOutputData outputData);
}
