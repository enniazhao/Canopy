package csc207.g2.usecase.pomodoro;

/**
 * Driven port for scheduling periodic 1-second ticks (e.g., via {@code javax.swing.Timer} in the UI layer
 * or a deterministic fake in unit tests).
 */
public interface PomodoroTicker {

    /** Starts delivering 1-second ticks to {@code onTick}. */
    void start(Runnable onTick);

    /** Stops delivering ticks if currently active. */
    void stop();
}
