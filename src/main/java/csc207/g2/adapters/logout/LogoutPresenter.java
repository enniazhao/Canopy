package csc207.g2.adapters.logout;

import csc207.g2.adapters.ViewManagerModel;
import csc207.g2.adapters.login.LoginViewModel;
import csc207.g2.adapters.settings.SettingsState;
import csc207.g2.adapters.settings.SettingsViewModel;
import csc207.g2.usecase.logout.LogoutOutputBoundary;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LogoutPresenter implements LogoutOutputBoundary {

    private final SettingsViewModel settingsViewModel;
    private final ViewManagerModel viewManagerModel;

    @Override
    public void prepareSuccessView() {
        settingsViewModel.update(new SettingsState("", "", "Logged out.", null));
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.firePropertyChange();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        settingsViewModel.update(settingsViewModel.getState().failed(errorMessage));
    }
}
