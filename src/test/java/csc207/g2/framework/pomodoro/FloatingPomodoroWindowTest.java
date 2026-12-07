package csc207.g2.framework.pomodoro;

import csc207.g2.adapters.pomodoro.PomodoroController;
import csc207.g2.adapters.pomodoro.PomodoroPresenter;
import csc207.g2.adapters.pomodoro.PomodoroViewModel;
import csc207.g2.entities.PomodoroSession;
import csc207.g2.usecase.pomodoro.PomodoroInteractor;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FloatingPomodoroWindowTest {

    @Test
    void minimizingKeepsTheSameTimerRunningAndExpandingRestoresTheFullCard() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "needs a graphical desktop");

        PomodoroViewModel viewModel = new PomodoroViewModel();
        SwingPomodoroTicker ticker = new SwingPomodoroTicker(1000);
        PomodoroInteractor interactor = new PomodoroInteractor(
                new PomodoroSession(90, 30), ticker, new PomodoroPresenter(viewModel));
        interactor.publishCurrentState();
        PomodoroController controller = new PomodoroController(interactor);

        JFrame[] owner = new JFrame[1];
        FloatingPomodoroWindow[] window = new FloatingPomodoroWindow[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                owner[0] = new JFrame("owner");
                window[0] = new FloatingPomodoroWindow(owner[0], viewModel, controller);

                assertFalse(window[0].isMinimized());
                assertEquals("01:30", window[0].panel().getTimerText());
                assertEquals("01:30", window[0].pill().getTimerText());

                int expandedHeight = window[0].getHeight();
                window[0].panel().clickStartPause();
                window[0].minimize();
                assertTrue(window[0].isMinimized());
                assertTrue(window[0].getHeight() < expandedHeight, "the pill should be smaller than the full card");
                assertTrue(ticker.isRunning());
                assertEquals("Pause", window[0].pill().getStartPauseText());

                window[0].pill().clickStartPause();
                assertFalse(ticker.isRunning());
                assertEquals("Start", window[0].pill().getStartPauseText());

                window[0].pill().clickExpand();
                assertFalse(window[0].isMinimized());
                assertEquals(expandedHeight, window[0].getHeight());
                assertEquals("Start", window[0].panel().getStartPauseText());
            });
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                ticker.stop();
                if (window[0] != null) {
                    window[0].dispose();
                }
                if (owner[0] != null) {
                    owner[0].dispose();
                }
            });
        }
    }
}
