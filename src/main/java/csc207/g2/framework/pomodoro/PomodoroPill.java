package csc207.g2.framework.pomodoro;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.pomodoro.PomodoroController;
import csc207.g2.adapters.pomodoro.PomodoroState;
import csc207.g2.adapters.pomodoro.PomodoroViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;

/**
 * Minimized Pomodoro timer: just the countdown, a start/pause button and an expand button.
 * Observes {@link PomodoroViewModel} so it stays in sync with the expanded {@link PomodoroPanel}.
 */
final class PomodoroPill extends JPanel implements PropertyChangeListener {

    private final PomodoroViewModel viewModel;

    private final JLabel timerLabel = new JLabel("25:00", SwingConstants.CENTER);
    private final JButton startPauseButton = new JButton("Start");
    private final JButton expandButton = new JButton("▲");

    PomodoroPill(PomodoroViewModel viewModel, PomodoroController controller) {
        super(new FlowLayout(FlowLayout.CENTER, 8, 0));
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel must not be null");
        Objects.requireNonNull(controller, "controller must not be null");
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 8));

        timerLabel.setName("pomodoro.pill.timer");
        timerLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +3");
        timerLabel.setToolTipText("Click to expand");
        timerLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        startPauseButton.setName("pomodoro.pill.startPause");
        startPauseButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        startPauseButton.putClientProperty(FlatClientProperties.STYLE, "margin: 2,10,2,10");
        startPauseButton.setFocusable(false);
        startPauseButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startPauseButton.addActionListener(e -> controller.toggleStartPause());

        expandButton.setName("pomodoro.pill.expand");
        expandButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "mini");
        expandButton.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        expandButton.setToolTipText("Expand timer");
        expandButton.setFocusable(false);
        expandButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        add(timerLabel);
        add(startPauseButton);
        add(expandButton);

        this.viewModel.addPropertyChangeListener(this);
        applyState(this.viewModel.getState());
    }

    /** Registers what to do when the user asks to expand the timer. */
    void setOnExpand(Runnable onExpand) {
        expandButton.addActionListener(e -> onExpand.run());
    }

    /** The label that doubles as a click-to-expand and drag handle. */
    JLabel dragHandle() {
        return timerLabel;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        PomodoroState state = viewModel.getState();
        if (state != null && PomodoroViewModel.STATE_CHANGED.equals(evt.getPropertyName())) {
            applyState(state);
        }
    }

    private void applyState(PomodoroState state) {
        timerLabel.setText(state.formattedTime());
        startPauseButton.setText(state.running() ? "Pause" : "Start");
    }

    // ---- package-visible helpers for UI testing ----

    String getTimerText() {
        return timerLabel.getText();
    }

    String getStartPauseText() {
        return startPauseButton.getText();
    }

    void clickStartPause() {
        startPauseButton.doClick();
    }

    void clickExpand() {
        expandButton.doClick();
    }
}
