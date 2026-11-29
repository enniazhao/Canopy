package csc207.g2.adapters.settings;

import csc207.g2.adapters.ViewModel;

/** ViewModel for saving settings. The state is true once the latest save succeeded. */
public class SettingsViewModel extends ViewModel<Boolean> {

    public SettingsViewModel() {
        super("settings");
        setState(false);
    }
}
