package csc207.g2.adapters.login;

import csc207.g2.adapters.ViewManagerModel;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.settings.OverdueCutoffOption;
import csc207.g2.adapters.settings.SettingsState;
import csc207.g2.adapters.settings.SettingsViewModel;
import csc207.g2.usecase.login.LoginOutputBoundary;
import csc207.g2.usecase.login.LoginOutputData;
import lombok.RequiredArgsConstructor;

/**
 * Presenter for the Login use case.
 */
@RequiredArgsConstructor
public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;
    private final SettingsViewModel settingsViewModel;
    private final DashboardViewModel dashboardViewModel;

    public LoginPresenter(LoginViewModel loginViewModel,
                          ViewManagerModel viewManagerModel,
                          SettingsViewModel settingsViewModel) {
        this(loginViewModel, viewManagerModel, settingsViewModel, null);
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        LoginState state = loginViewModel.getState();
        state.setErrorMessage(null);
        state.setLoggedIn(true);
        loginViewModel.firePropertyChange();
        OverdueCutoffOption cutoff = OverdueCutoffOption.fromLimit(outputData.overdueLimit());
        if (dashboardViewModel != null) {
            dashboardViewModel.setOverdueCutoff(cutoff);
        }
        settingsViewModel.update(new SettingsState(outputData.canvasDomain(), outputData.canvasToken(),
                cutoff, settingsViewModel.getState().effectiveTextSize(),
                "Connected to " + outputData.canvasDomain(), null));

        // go to the dashboard page
        viewManagerModel.setState("dashboard");
        viewManagerModel.firePropertyChange();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        LoginState state = loginViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setLoggedIn(false);
        loginViewModel.firePropertyChange();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.firePropertyChange();
    }
}
