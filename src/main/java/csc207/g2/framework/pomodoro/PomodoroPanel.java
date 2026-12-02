package csc207.g2.framework.pomodoro;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.pomodoro.PomodoroController;
import csc207.g2.adapters.pomodoro.PomodoroState;
import csc207.g2.adapters.pomodoro.PomodoroViewModel;
import csc207.g2.framework.components.Toast;
import csc207.g2.usecase.pomodoro.PomodoroPhase;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;
import csc207.g2.entities.PomodoroSession;
import java.awt.GridLayout;

/**
 * Compact Pomodoro focus timer bar docked in the dashboard workspace.
 * Observes {@link PomodoroViewModel} and delegates user actions to {@link PomodoroController}.
 */
public class PomodoroPanel extends JPanel implements PropertyChangeListener {

    private static final String MUTED = "foreground: $Label.disabledForeground";
    private static final String NO_TASK_PLACEHOLDER = "Select a task to focus";

    private final PomodoroViewModel viewModel;
    private final PomodoroController controller;

    private final JToggleButton workToggle = new JToggleButton("Focus");
    private final JToggleButton breakToggle = new JToggleButton("Break");
    private final JLabel timerLabel = new JLabel("25:00", SwingConstants.CENTER);
    private final JLabel sessionsLabel = new JLabel("0 sessions");
    private final JLabel focusPrefixLabel = new JLabel("Focusing on:");
    private final JLabel focusTaskLabel = new JLabel(NO_TASK_PLACEHOLDER);
    private final JButton startPauseButton = new JButton("Start");
    private final JButton resetButton = new JButton("Reset");

    private static final int STEP_MINUTES = PomodoroSession.ADJUST_STEP_SECONDS / 60;
    private static final int MIN_MINUTES = PomodoroSession.MIN_DURATION_SECONDS / 60;
    private static final int MAX_MINUTES = PomodoroSession.MAX_DURATION_SECONDS / 60;

    private final JLabel workMinutesLabel = new JLabel("25m");
    private final JLabel breakMinutesLabel = new JLabel("5m");
    private final JButton workUp = new JButton("\u25B2");
    private final JButton workDown = new JButton("\u25BC");
    private final JButton breakUp = new JButton("\u25B2");
    private final JButton breakDown = new JButton("\u25BC");

    private boolean syncingUi;
    private double progress;
    private PomodoroPhase currentPhase = PomodoroPhase.WORK;

    public PomodoroPanel(PomodoroViewModel viewModel, PomodoroController controller) {
        super(new BorderLayout());
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel must not be null");
        this.controller = Objects.requireNonNull(controller, "controller must not be null");

        putClientProperty(FlatClientProperties.STYLE,
                "background: darken($Panel.background, 2%);"
                        + "border: 1,0,0,0,$Component.borderColor");

        JPanel content = new JPanel(new BorderLayout(14, 0));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        content.add(buildTimerCluster(), BorderLayout.WEST);
        content.add(buildFocusCluster(), BorderLayout.CENTER);
        content.add(buildControlsCluster(), BorderLayout.EAST);
        add(content, BorderLayout.CENTER);

        wireActions();
        this.viewModel.addPropertyChangeListener(this);
        applyState(this.viewModel.getState());
    }

    private JPanel buildTimerCluster() {
        JPanel cluster = new JPanel();
        cluster.setLayout(new BoxLayout(cluster, BoxLayout.X_AXIS));
        cluster.setOpaque(false);

        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(workToggle);
        modeGroup.add(breakToggle);

        styleModeToggle(workToggle);
        styleModeToggle(breakToggle);
        workToggle.setSelected(true);

        JPanel modeSwitch = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        modeSwitch.setOpaque(false);
        modeSwitch.add(workToggle);
        modeSwitch.add(buildStepper(PomodoroPhase.WORK, workMinutesLabel, workUp, workDown));
        modeSwitch.add(breakToggle);
        modeSwitch.add(buildStepper(PomodoroPhase.BREAK, breakMinutesLabel, breakUp, breakDown));

        timerLabel.setName("pomodoro.timer");
        timerLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "h2");
        timerLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +3");
        Dimension timerSize = new Dimension(84, timerLabel.getPreferredSize().height);
        timerLabel.setPreferredSize(timerSize);
        timerLabel.setMinimumSize(timerSize);

        sessionsLabel.setName("pomodoro.sessions");
        sessionsLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        sessionsLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);

        JSeparator divider = new JSeparator(SwingConstants.VERTICAL);
        divider.setPreferredSize(new Dimension(1, 22));
        divider.setMaximumSize(new Dimension(1, 22));

        cluster.add(modeSwitch);
        cluster.add(Box.createHorizontalStrut(10));
        cluster.add(timerLabel);
        cluster.add(Box.createHorizontalStrut(8));
        cluster.add(sessionsLabel);
        cluster.add(Box.createHorizontalStrut(14));
        cluster.add(divider);
        return cluster;
    }

    private JPanel buildFocusCluster() {
        JPanel cluster = new JPanel(new BorderLayout(6, 0));
        cluster.setOpaque(false);

        focusPrefixLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        focusPrefixLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);

        focusTaskLabel.setName("pomodoro.focusedTask");
        focusTaskLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);

        cluster.add(focusPrefixLabel, BorderLayout.WEST);
        cluster.add(focusTaskLabel, BorderLayout.CENTER);
        return cluster;
    }

    private JPanel buildControlsCluster() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        controls.setOpaque(false);

        startPauseButton.setName("pomodoro.startPause");
        startPauseButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        startPauseButton.putClientProperty(FlatClientProperties.STYLE, "margin: 4,14,4,14");
        startPauseButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Dimension startSize = new Dimension(
                Math.max(82, startPauseButton.getPreferredSize().width),
                startPauseButton.getPreferredSize().height);
        startPauseButton.setPreferredSize(startSize);

        resetButton.setName("pomodoro.reset");
        resetButton.putClientProperty(FlatClientProperties.STYLE, "margin: 4,12,4,12");
        resetButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        controls.add(startPauseButton);
        controls.add(resetButton);
        return controls;
    }

    private void styleModeToggle(JToggleButton toggle) {
        toggle.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        toggle.putClientProperty(FlatClientProperties.STYLE, "margin: 3,10,3,10");
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JPanel buildStepper(PomodoroPhase phase, JLabel minutes, JButton up, JButton down) {
        minutes.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        minutes.putClientProperty(FlatClientProperties.STYLE, MUTED);
        for (JButton arrow : new JButton[] {up, down}) {
            arrow.putClientProperty(FlatClientProperties.STYLE_CLASS, "mini");
            arrow.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                    FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
            arrow.putClientProperty(FlatClientProperties.STYLE, "margin: 0,4,0,4");
            arrow.setFocusable(false);
            arrow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        up.setToolTipText("Add " + STEP_MINUTES + " minutes");
        down.setToolTipText("Remove " + STEP_MINUTES + " minutes");
        up.addActionListener(e -> controller.adjustDuration(phase, STEP_MINUTES));
        down.addActionListener(e -> controller.adjustDuration(phase, -STEP_MINUTES));

        JPanel arrows = new JPanel(new GridLayout(2, 1, 0, 0));
        arrows.setOpaque(false);
        arrows.add(up);
        arrows.add(down);

        JPanel stepper = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        stepper.setOpaque(false);
        stepper.add(minutes);
        stepper.add(arrows);
        return stepper;
    }

    private void wireActions() {
        workToggle.addActionListener(e -> {
            if (!syncingUi && workToggle.isSelected()) {
                controller.switchMode(PomodoroPhase.WORK);
            }
        });
        breakToggle.addActionListener(e -> {
            if (!syncingUi && breakToggle.isSelected()) {
                controller.switchMode(PomodoroPhase.BREAK);
            }
        });
        startPauseButton.addActionListener(e -> controller.toggleStartPause());
        resetButton.addActionListener(e -> controller.reset());
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        PomodoroState state = viewModel.getState();
        if (state == null) {
            return;
        }
        if (PomodoroViewModel.STATE_CHANGED.equals(evt.getPropertyName())) {
            applyState(state);
        } else if (PomodoroViewModel.NOTIFICATION_CHANGED.equals(evt.getPropertyName())) {
            showCompletionNotification(state);
        }
    }

    private void applyState(PomodoroState state) {
        syncingUi = true;
        try {
            currentPhase = state.phase();
            progress = state.progress();

            workToggle.setSelected(state.phase() == PomodoroPhase.WORK);
            breakToggle.setSelected(state.phase() == PomodoroPhase.BREAK);

            timerLabel.setText(state.formattedTime());
            sessionsLabel.setText(state.sessionCountLabel());
            startPauseButton.setText(state.running() ? "Pause" : "Start");

            workToggle.setEnabled(!state.running());
            breakToggle.setEnabled(!state.running());

            workMinutesLabel.setText(state.workMinutes() + "m");
            breakMinutesLabel.setText(state.breakMinutes() + "m");
            boolean idle = !state.running();
            boolean fresh = state.progress() <= 0.0;
            boolean workEditable = idle && (state.phase() != PomodoroPhase.WORK || fresh);
            boolean breakEditable = idle && (state.phase() != PomodoroPhase.BREAK || fresh);
            workUp.setEnabled(workEditable && state.workMinutes() < MAX_MINUTES);
            workDown.setEnabled(workEditable && state.workMinutes() > MIN_MINUTES);
            breakUp.setEnabled(breakEditable && state.breakMinutes() < MAX_MINUTES);
            breakDown.setEnabled(breakEditable && state.breakMinutes() > MIN_MINUTES);

            if (state.hasFocusedTask() && state.focusedTaskLabel() != null) {
                focusPrefixLabel.setVisible(true);
                focusTaskLabel.setText(state.focusedTaskLabel());
                focusTaskLabel.setToolTipText(state.focusedTaskLabel());
                focusTaskLabel.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
            } else {
                focusPrefixLabel.setVisible(false);
                focusTaskLabel.setText(NO_TASK_PLACEHOLDER);
                focusTaskLabel.setToolTipText(null);
                focusTaskLabel.putClientProperty(FlatClientProperties.STYLE, MUTED);
            }
            repaint();
        } finally {
            syncingUi = false;
        }
    }

    private void showCompletionNotification(PomodoroState state) {
        String message = state.notificationMessage();
        if (message == null || message.isBlank()) {
            return;
        }
        if (state.workCompleted()) {
            Toast.success(message);
        } else {
            Toast.info(message);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (progress <= 0.0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Color accent = currentPhase == PomodoroPhase.WORK
                ? UIManager.getColor("Component.accentColor")
                : UIManager.getColor("Component.success.focusedBorderColor");
        if (accent == null) {
            accent = new Color(0x2E7D5B);
        }
        int barWidth = (int) Math.round(getWidth() * Math.min(1.0, progress));
        g2.setColor(accent);
        g2.fillRect(0, 1, barWidth, 2);
        g2.dispose();
    }

    // ---- package-visible helpers for UI testing ----

    String getTimerText() {
        return timerLabel.getText();
    }

    String getSessionsText() {
        return sessionsLabel.getText();
    }

    String getFocusedTaskText() {
        return focusTaskLabel.getText();
    }

    String getStartPauseText() {
        return startPauseButton.getText();
    }

    boolean isWorkSelected() {
        return workToggle.isSelected();
    }

    boolean isBreakSelected() {
        return breakToggle.isSelected();
    }

    void clickStartPause() {
        startPauseButton.doClick();
    }

    void clickReset() {
        resetButton.doClick();
    }

    void clickBreakMode() {
        breakToggle.doClick();
    }

    void clickWorkMode() {
        workToggle.doClick();
    }
}
