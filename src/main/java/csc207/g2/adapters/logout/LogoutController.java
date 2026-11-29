package csc207.g2.adapters.logout;

import csc207.g2.usecase.logout.LogoutInputBoundary;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LogoutController {

    private final LogoutInputBoundary logoutInteractor;

    public void execute() {
        logoutInteractor.execute();
    }
}
