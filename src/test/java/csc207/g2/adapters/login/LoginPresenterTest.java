package csc207.g2.adapters.login;

import csc207.g2.adapters.ViewManagerModel;
import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.settings.OverdueCutoffOption;
import csc207.g2.adapters.settings.SettingsViewModel;
import csc207.g2.usecase.login.LoginOutputData;
import csc207.g2.usecase.settings.OverdueLimit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginPresenterTest {

    @Test
    void prepareSuccessViewUpdatesLoginStateAndNavigatesToDashboard() {
        LoginViewModel loginViewModel = new LoginViewModel();
        loginViewModel.getState().setErrorMessage("old error");
        ViewManagerModel viewManagerModel = new ViewManagerModel();
        List<String> navigatedViews = new ArrayList<>();
        viewManagerModel.addPropertyChangeListener(evt -> navigatedViews.add((String) evt.getNewValue()));

        SettingsViewModel settingsViewModel = new SettingsViewModel();
        DashboardViewModel dashboardViewModel = new DashboardViewModel();
        LoginPresenter presenter = new LoginPresenter(
                loginViewModel, viewManagerModel, settingsViewModel, dashboardViewModel);
        presenter.prepareSuccessView(new LoginOutputData(
                true, "https://canvas.example", "token", OverdueLimit.THREE_MONTHS));

        assertTrue(loginViewModel.getState().isLoggedIn());
        assertNull(loginViewModel.getState().getErrorMessage());
        assertEquals(OverdueCutoffOption.THREE_MONTHS, settingsViewModel.getState().overdueCutoff());
        assertEquals(OverdueCutoffOption.THREE_MONTHS, dashboardViewModel.getOverdueCutoff());
        assertEquals("dashboard", viewManagerModel.getState());
        assertEquals(List.of("dashboard"), navigatedViews);
    }

    @Test
    void prepareFailViewUpdatesLoginStateAndNavigatesToLogin() {
        LoginViewModel loginViewModel = new LoginViewModel();
        ViewManagerModel viewManagerModel = new ViewManagerModel();
        List<String> navigatedViews = new ArrayList<>();
        viewManagerModel.addPropertyChangeListener(evt -> navigatedViews.add((String) evt.getNewValue()));

        LoginPresenter presenter = new LoginPresenter(loginViewModel, viewManagerModel, new SettingsViewModel());
        presenter.prepareFailView(null);

        assertFalse(loginViewModel.getState().isLoggedIn());
        assertNull(loginViewModel.getState().getErrorMessage());
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getState());
        assertEquals(List.of(LoginViewModel.VIEW_NAME), navigatedViews);

        presenter.prepareFailView("Invalid token");

        assertFalse(loginViewModel.getState().isLoggedIn());
        assertEquals("Invalid token", loginViewModel.getState().getErrorMessage());
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getState());
        assertEquals(List.of(LoginViewModel.VIEW_NAME, LoginViewModel.VIEW_NAME), navigatedViews);
    }
}
