package csc207.g2.adapters.logout;

import csc207.g2.adapters.ViewManagerModel;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.login.LoginViewModel;
import csc207.g2.adapters.settings.OverdueCutoffOption;
import csc207.g2.adapters.settings.SettingsState;
import csc207.g2.adapters.settings.SettingsViewModel;
import csc207.g2.usecase.logout.LogoutOutputBoundary;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LogoutPresenter implements LogoutOutputBoundary {

    private final SettingsViewModel settingsViewModel;
    private final ViewManagerModel viewManagerModel;
    private final DashboardViewModel dashboardViewModel;

    public LogoutPresenter(SettingsViewModel settingsViewModel, ViewManagerModel viewManagerModel) {
        this(settingsViewModel, viewManagerModel, null);
    }

    @Override
    public void prepareSuccessView() {
        if (dashboardViewModel != null) {
            dashboardViewModel.setOverdueCutoff(OverdueCutoffOption.DEFAULT);
        }
        // Text size is kept on logout, so the login screen stays readable.
        settingsViewModel.update(new SettingsState("", "", OverdueCutoffOption.DEFAULT,
                settingsViewModel.getState().effectiveTextSize(), "Logged out.", null));
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.firePropertyChange();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        settingsViewModel.update(settingsViewModel.getState().failed(errorMessage));
    }
}
