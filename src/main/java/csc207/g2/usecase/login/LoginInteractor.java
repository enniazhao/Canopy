package csc207.g2.usecase.login;

/**
 * Validates Canvas credentials with field-specific feedback before delegating to the presenter.
 */
public class LoginInteractor implements LoginInputBoundary {

    private final LoginOutputBoundary outputBoundary;

    public LoginInteractor(LoginOutputBoundary outputBoundary) {
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(LoginInputData inputData) {
        if (inputData == null) {
            outputBoundary.prepareFailView("Enter your Canvas domain (e.g. q.utoronto.ca) and personal access token.");
            return;
        }

        String domain = inputData.canvasDomain() != null ? inputData.canvasDomain().strip() : "";
        String apiKey = inputData.apiKey() != null ? inputData.apiKey().strip() : "";

        boolean domainMissing = domain.isEmpty();
        boolean keyMissing = apiKey.isEmpty();

        if (domainMissing && keyMissing) {
            outputBoundary.prepareFailView("Canvas URL and API key are both required to connect to Canvas.");
            return;
        }
        if (domainMissing) {
            outputBoundary.prepareFailView("Enter your Canvas domain (for example, q.utoronto.ca) without https://.");
            return;
        }
        if (domain.contains("://") || domain.contains("/") || domain.contains(" ")) {
            outputBoundary.prepareFailView("Enter just the host domain (like q.utoronto.ca) without https://, paths, or spaces.");
            return;
        }
        if (!domain.contains(".")) {
            outputBoundary.prepareFailView("That doesn't look like a valid domain—include a host like q.utoronto.ca.");
            return;
        }
        if (keyMissing) {
            outputBoundary.prepareFailView("Paste your Canvas API access token so Canopy can authenticate requests.");
            return;
        }

        outputBoundary.prepareSuccessView(new LoginOutputData(domain));
    }
}