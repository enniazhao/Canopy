package csc207.g2.usecase.login;

import csc207.g2.entities.Configuration;
import csc207.g2.usecase.ConfigDataAccessInterface;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LoginInteractor implements LoginInputBoundary {
    private final LoginOutputBoundary presenter;
    private final ConfigDataAccessInterface configDataAccess;
    private final CanvasDataAccessInterface canvasDataAccess;

    @Override
    public void execute(LoginInputData inputData) {
        String domain = inputData.canvasDomain();
        String token = inputData.canvasToken();
        if (domain == null || token == null || domain.isBlank() || token.isBlank()) {
            presenter.prepareFailView("Canvas domain/token cannot be null");
            return;
        }

        if (!domain.startsWith("https://")) {
            domain = "https://" + domain;
        }
        if (domain.endsWith("/")) {
            domain = domain.substring(0, domain.length() - 1);
        }
        Configuration candidate = new Configuration();
        candidate.setCanvasDomain(domain);
        candidate.setApiKey(token);
        if (!canvasDataAccess.validateCredentials(candidate)) {
            presenter.prepareFailView("Failed to log in with provided token");
            return;
        }
        if (!configDataAccess.saveConfig(candidate, true)) {
            presenter.prepareFailView("Couldn't save Canvas credentials");
            return;
        }
        presenter.prepareSuccessView(new LoginOutputData(true));
    }
}
