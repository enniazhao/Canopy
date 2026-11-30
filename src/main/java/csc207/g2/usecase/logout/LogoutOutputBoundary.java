package csc207.g2.usecase.logout;

public interface LogoutOutputBoundary {
    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}
