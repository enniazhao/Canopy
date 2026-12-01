package csc207.g2.adapters.settings;

import csc207.g2.adapters.ViewModel;

/** ViewModel for the settings page. */
public class SettingsViewModel extends ViewModel<SettingsState> {

    public SettingsViewModel() {
        super("settings");
        setState(new SettingsState("", "", OverdueCutoffOption.DEFAULT, TextSizeOption.DEFAULT, null, null));
    }

    /** Replaces the state and notifies the view. */
    public void update(SettingsState state) {
        setState(state);
        firePropertyChange();
    }
}
