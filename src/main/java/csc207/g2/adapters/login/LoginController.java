package csc207.g2.adapters.login;

import csc207.g2.usecase.login.LoginInputBoundary;
import csc207.g2.usecase.login.LoginInputData;

public class LoginController {

    private final LoginInputBoundary loginInteractor;

    public LoginController(LoginInputBoundary loginInteractor) {
        this.loginInteractor = loginInteractor;
    }

    public void onLogin(String canvasDomain, String apiKey) {
        loginInteractor.execute(new LoginInputData(canvasDomain, apiKey));
    }
}