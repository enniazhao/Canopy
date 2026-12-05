package csc207.g2.adapters.ai;

import csc207.g2.adapters.ViewModel;

/** ViewModel for the AI study breakdown assistant dialog. */
public class AiBreakdownViewModel extends ViewModel<AiBreakdownState> {

    public AiBreakdownViewModel() {
        super("ai-breakdown");
        setState(AiBreakdownState.idle());
    }

    /** Replaces the current breakdown state and notifies listeners. */
    public void update(AiBreakdownState state) {
        setState(state);
        firePropertyChange();
    }
}
