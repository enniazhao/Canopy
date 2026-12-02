package csc207.g2.usecase.pomodoro;

import csc207.g2.entities.PomodoroMode;

/**
 * Use-case representation of the Pomodoro timer phase so adapters and views do not depend on entities.
 */
public enum PomodoroPhase {
    WORK(PomodoroMode.WORK),
    BREAK(PomodoroMode.BREAK);

    private final PomodoroMode mode;

    PomodoroPhase(PomodoroMode mode) {
        this.mode = mode;
    }

    public PomodoroMode toEntity() {
        return mode;
    }

    public static PomodoroPhase fromEntity(PomodoroMode mode) {
        if (mode == null) {
            return WORK;
        }
        return mode == PomodoroMode.BREAK ? BREAK : WORK;
    }
}
