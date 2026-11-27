package csc207.g2.adapters.login;

import csc207.g2.usecase.login.LoginInputBoundary;
import csc207.g2.usecase.login.LoginInputData;
import lombok.RequiredArgsConstructor;

/**
 * Controller for the Login use case.
 */
@RequiredArgsConstructor
public class LoginController {

    private final LoginInputBoundary loginInteractor;

    public void execute(String canvasDomain, String canvasToken) {
        LoginInputData data = new LoginInputData(canvasDomain, canvasToken);
        loginInteractor.execute(data);
    }

    public void attemptAutoLogin() {
        loginInteractor.attemptAutoLogin();
    }
}
