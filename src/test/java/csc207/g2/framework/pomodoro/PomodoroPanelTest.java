package csc207.g2.framework.pomodoro;

import csc207.g2.adapters.pomodoro.PomodoroController;
import csc207.g2.adapters.pomodoro.PomodoroPresenter;
import csc207.g2.adapters.pomodoro.PomodoroViewModel;
import csc207.g2.entities.PomodoroSession;
import csc207.g2.usecase.pomodoro.PomodoroInteractor;
import org.junit.jupiter.api.Test;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PomodoroPanelTest {

    @Test
    void countdownUpdatesSmoothlyViaSwingTimerAndSurvivesCardViewSwitches() throws Exception {
        PomodoroViewModel viewModel = new PomodoroViewModel();
        SwingPomodoroTicker ticker = new SwingPomodoroTicker(40);
        PomodoroInteractor interactor = new PomodoroInteractor(
                new PomodoroSession(3, 2), ticker, new PomodoroPresenter(viewModel));
        interactor.publishCurrentState();
        PomodoroController controller = new PomodoroController(interactor);

        AtomicReference<PomodoroPanel> panelRef = new AtomicReference<>();
        CardLayout cards = new CardLayout();
        JPanel pageHost = new JPanel(cards);
        pageHost.add(new JPanel(), "tasks");
        pageHost.add(new JPanel(), "summary");
        pageHost.add(new JPanel(), "settings");

        CountDownLatch workCompleted = new CountDownLatch(1);
        viewModel.addPropertyChangeListener(evt -> {
            if (PomodoroViewModel.NOTIFICATION_CHANGED.equals(evt.getPropertyName())) {
                workCompleted.countDown();
            }
        });

        try {
            SwingUtilities.invokeAndWait(() -> {
                PomodoroPanel panel = new PomodoroPanel(viewModel, controller);
                panelRef.set(panel);

                JPanel workspace = new JPanel(new BorderLayout());
                workspace.add(pageHost, BorderLayout.CENTER);
                workspace.add(panel, BorderLayout.SOUTH);

                controller.followSelectedTask("42", "Write Report", "CSC207");
                assertEquals("CSC207 \u2014 Write Report", panel.getFocusedTaskText());

                panel.clickStartPause();
                assertEquals("Pause", panel.getStartPauseText());
                assertTrue(ticker.isRunning());

                // Simulate switching views in the sidebar while the timer is actively ticking.
                cards.show(pageHost, "summary");
                cards.show(pageHost, "settings");
                cards.show(pageHost, "tasks");
            });

            assertTrue(workCompleted.await(5, TimeUnit.SECONDS), "Expected Swing timer to finish work session");

            SwingUtilities.invokeAndWait(() -> {
                PomodoroPanel panel = panelRef.get();
                assertFalse(ticker.isRunning());
                assertEquals("Start", panel.getStartPauseText());
                assertEquals("1 session", panel.getSessionsText());
                assertEquals("00:02", panel.getTimerText());
                assertTrue(panel.isBreakSelected());
                assertFalse(panel.isWorkSelected());

                panel.clickWorkMode();
                assertTrue(panel.isWorkSelected());
                assertEquals("00:03", panel.getTimerText());

                panel.clickReset();
                assertEquals("00:03", panel.getTimerText());
            });
        } finally {
            SwingUtilities.invokeAndWait(ticker::stop);
        }
    }
}
