package csc207.g2.adapters.settings;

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

    @Override
    public void prepareSuccessView(LoginOutputData data) {
        settingsViewModel.update(new SettingsState(
                data.canvasDomain(),
                data.canvasToken(),
                OverdueCutoffOption.fromLimit(data.overdueLimit()),
                settingsViewModel.getState().effectiveTextSize(),
                "Saved Canvas credentials.",
                null));
    }

    @Override
    public void prepareFailView(String errorMessage) {
        settingsViewModel.update(settingsViewModel.getState()
                .failed("Couldn't save Canvas credentials: " + errorMessage));
    }
}
