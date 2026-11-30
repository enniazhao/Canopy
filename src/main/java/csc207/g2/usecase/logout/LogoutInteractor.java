package csc207.g2.usecase.logout;

import lombok.RequiredArgsConstructor;

/** Forgets the saved Canvas credentials and the Canvas data cached for them. */
@RequiredArgsConstructor
public class LogoutInteractor implements LogoutInputBoundary {

    private final LogoutOutputBoundary presenter;
    private final LogoutDataAccessInterface configDataAccess;
    private final LogoutCacheDataAccessInterface cacheDataAccess;

    @Override
    public void execute() {
        // Cache first: if it can't be removed the user stays logged in, rather than leaving
        // their courses behind for whoever logs in next.
        if (!cacheDataAccess.clearSnapshot()) {
            presenter.prepareFailView("Couldn't log out: the saved course data could not be cleared.");
            return;
        }
        if (!configDataAccess.clearConfig()) {
            presenter.prepareFailView("Couldn't log out: the saved credentials could not be cleared.");
            return;
        }
        presenter.prepareSuccessView();
    }
}
