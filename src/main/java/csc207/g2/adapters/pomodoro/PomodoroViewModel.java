package csc207.g2.adapters.pomodoro;

import csc207.g2.adapters.ViewModel;

/**
 * Observable ViewModel for the Pomodoro focus timer.
 */
public class PomodoroViewModel extends ViewModel<PomodoroState> {

    public static final String STATE_CHANGED = "state";
    public static final String NOTIFICATION_CHANGED = "notification";

    public PomodoroViewModel() {
        super("pomodoro");
        setState(PomodoroState.initial());
    }

    /** Updates the timer state and emits a separate notification event when a session completes. */
    public void update(PomodoroState state) {
        setState(state);
        firePropertyChange(STATE_CHANGED);
        if (state.notificationMessage() != null && !state.notificationMessage().isBlank()) {
            firePropertyChange(NOTIFICATION_CHANGED);
        }
    }
}
