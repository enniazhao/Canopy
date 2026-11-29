package csc207.g2.adapters.settings;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.usecase.login.LoginOutputBoundary;
import csc207.g2.usecase.login.LoginOutputData;
import lombok.RequiredArgsConstructor;

/**
 * Presents the result of changing credentials from Settings. Unlike the login presenter, it keeps the user
 * on the current page when the credentials are rejected.
 */
@RequiredArgsConstructor
public class SettingsPresenter implements LoginOutputBoundary {

    private final SettingsViewModel settingsViewModel;
    private final DashboardViewModel dashboardViewModel;

    @Override
    public void prepareSuccessView(LoginOutputData data) {
        settingsViewModel.setState(true);
        settingsViewModel.firePropertyChange();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        settingsViewModel.setState(false);
        settingsViewModel.firePropertyChange();
        dashboardViewModel.setErrorMessage("Couldn't save Canvas credentials: " + errorMessage);
    }
}
