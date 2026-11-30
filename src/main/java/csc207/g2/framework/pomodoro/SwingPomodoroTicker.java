package csc207.g2.framework.pomodoro;

import csc207.g2.usecase.pomodoro.PomodoroTicker;

import javax.swing.Timer;
import java.util.Objects;

/**
 * {@link PomodoroTicker} backed by {@link javax.swing.Timer} so ticks fire smoothly
 * on the Swing Event Dispatch Thread without blocking the UI.
 */
public class SwingPomodoroTicker implements PomodoroTicker {

    public static final int DEFAULT_INTERVAL_MS = 1000;

    private final int intervalMs;
    private Timer timer;

    public SwingPomodoroTicker() {
        this(DEFAULT_INTERVAL_MS);
    }

    public SwingPomodoroTicker(int intervalMs) {
        if (intervalMs <= 0) {
            throw new IllegalArgumentException("intervalMs must be positive");
        }
        this.intervalMs = intervalMs;
    }

    @Override
    public void start(Runnable onTick) {
        Objects.requireNonNull(onTick, "onTick must not be null");
        stop();
        timer = new Timer(intervalMs, e -> onTick.run());
        timer.setInitialDelay(intervalMs);
        timer.setRepeats(true);
        timer.start();
    }

    @Override
    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    public boolean isRunning() {
        return timer != null && timer.isRunning();
    }
}
