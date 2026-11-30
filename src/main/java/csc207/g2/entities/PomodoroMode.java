package csc207.g2.entities;

/**
 * Operating mode of a Pomodoro timer session with its standard duration and next-phase transition.
 */
public enum PomodoroMode {
    WORK(25 * 60),
    BREAK(5 * 60);

    private final int defaultDurationSeconds;

    PomodoroMode(int defaultDurationSeconds) {
        this.defaultDurationSeconds = defaultDurationSeconds;
    }

    public int getDefaultDurationSeconds() {
        return defaultDurationSeconds;
    }

    /** Returns the opposite mode to transition into after this phase finishes. */
    public PomodoroMode next() {
        return this == WORK ? BREAK : WORK;
    }
}
