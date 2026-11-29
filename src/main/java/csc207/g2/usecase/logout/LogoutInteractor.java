package csc207.g2.usecase.logout;

import csc207.g2.usecase.ConfigDataAccessInterface;
import lombok.RequiredArgsConstructor;

/** Forgets the saved Canvas credentials. */
@RequiredArgsConstructor
public class LogoutInteractor implements LogoutInputBoundary {

    private final LogoutOutputBoundary presenter;
    private final ConfigDataAccessInterface configDataAccess;

    @Override
    public void execute() {
        if (!configDataAccess.clearConfig()) {
            presenter.prepareFailView("Couldn't log out: the saved credentials could not be cleared.");
            return;
        }
        presenter.prepareSuccessView();
    }
}
