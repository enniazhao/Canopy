package csc207.g2.entities;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PomodoroTaskFocusTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void rejectsBlankTaskIdWithValidTitle(String taskId) {
        assertThrows(IllegalArgumentException.class,
                () -> new PomodoroTaskFocus(taskId, "Finish essay", "ENG100"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void rejectsBlankTitleWithValidTaskId(String title) {
        assertThrows(IllegalArgumentException.class,
                () -> new PomodoroTaskFocus("task-1", title, "ENG100"));
    }
}
