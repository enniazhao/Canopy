package csc207.g2.usecase.pomodoro;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PomodoroPhaseTest {

    @Test
    void nullEntityModeDefaultsToWork() {
        assertEquals(PomodoroPhase.WORK, PomodoroPhase.fromEntity(null));
    }
}
