package csc207.g2.usecase.login;

import csc207.g2.entities.Configuration;
import csc207.g2.entities.OverdueCutoff;
import csc207.g2.usecase.settings.OverdueLimit;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LoginInteractor implements LoginInputBoundary {
    private final LoginOutputBoundary presenter;
    private final LoginDataAccessInterface configDataAccess;
    private final CredentialsValidatorInterface canvasDataAccess;

    @Override
    public void execute(LoginInputData inputData) {
        String domain = inputData.canvasDomain();
        String token = inputData.canvasToken();
        if (domain == null || token == null || domain.isBlank() || token.isBlank()) {
            presenter.prepareFailView("Canvas domain/token cannot be null");
            return;
        }

        Configuration existing = configDataAccess.loadConfig();
        OverdueCutoff cutoff = existing != null ? existing.effectiveOverdueCutoff() : OverdueCutoff.DEFAULT;
        Configuration candidate = buildNormalizedConfiguration(domain, token, cutoff);
        if (!canvasDataAccess.validateCredentials(candidate)) {
            presenter.prepareFailView("Failed to log in with provided token");
            return;
        }
        if (!configDataAccess.saveConfig(candidate)) {
            presenter.prepareFailView("Couldn't save Canvas credentials");
            return;
        }
        presenter.prepareSuccessView(new LoginOutputData(
                true, candidate.getCanvasDomain(), candidate.getApiKey(), OverdueLimit.fromEntity(cutoff)));
    }

    @Override
    public void attemptAutoLogin() {
        Configuration saved = configDataAccess.loadConfig();
        if (saved == null
                || saved.getCanvasDomain() == null || saved.getCanvasDomain().isBlank()
                || saved.getApiKey() == null || saved.getApiKey().isBlank()) {
            presenter.prepareFailView(null);
            return;
        }

        OverdueCutoff cutoff = saved.effectiveOverdueCutoff();
        Configuration candidate = buildNormalizedConfiguration(saved.getCanvasDomain(), saved.getApiKey(), cutoff);
        if (!canvasDataAccess.validateCredentials(candidate)) {
            presenter.prepareFailView("Saved Canvas credentials could not be verified. Please log in again.");
            return;
        }

        if (!candidate.equals(saved)) {
            configDataAccess.saveConfig(candidate);
        }
        presenter.prepareSuccessView(new LoginOutputData(
                true, candidate.getCanvasDomain(), candidate.getApiKey(), OverdueLimit.fromEntity(cutoff)));
    }

    private static Configuration buildNormalizedConfiguration(
            String rawDomain, String rawToken, OverdueCutoff cutoff) {
        String domain = rawDomain.strip();
        String token = rawToken.strip();
        if (!domain.startsWith("https://") && !domain.startsWith("http://")) {
            domain = "https://" + domain;
        }
        while (domain.endsWith("/")) {
            domain = domain.substring(0, domain.length() - 1);
        }
        Configuration candidate = new Configuration();
        candidate.setCanvasDomain(domain);
        candidate.setApiKey(token);
        candidate.setOverdueCutoff(cutoff);
        return candidate;
    }
}
